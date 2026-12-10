package com.bhm;

import com.bhm.config.DatabaseManager;
import com.bhm.dao.InvoiceDao;
import com.bhm.model.Invoice;
import com.bhm.model.Contract;
import com.bhm.model.Room;
import com.bhm.model.UtilityReading;
import com.bhm.service.BillingService;
import com.bhm.service.ContractService;
import com.bhm.service.BackupService;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.nio.file.Files;
import java.sql.Connection;
import java.sql.Statement;
import java.sql.DriverManager;
import java.sql.ResultSet;

import static org.junit.jupiter.api.Assertions.*;

class UpgradeRulesTest {
    @TempDir static Path tempDir;
    private static String previousPath;

    @BeforeAll static void useIsolatedDatabase() {
        previousPath = System.getProperty("bhm.db.path");
        System.setProperty("bhm.db.path", tempDir.resolve("upgrade.db").toString());
        DatabaseManager.resetInstance();
    }

    @AfterAll static void restorePath() {
        if (previousPath == null) System.clearProperty("bhm.db.path");
        else System.setProperty("bhm.db.path", previousPath);
        DatabaseManager.resetInstance();
    }

    private void baseData(String start, String end, long rent, long deposit) throws Exception {
        DatabaseManager.getInstance().clearAllData();
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             Statement st = conn.createStatement()) {
            st.executeUpdate("INSERT INTO buildings(id,name,address) VALUES(1,'Tòa mẫu','Địa chỉ mẫu')");
            st.executeUpdate("INSERT INTO rooms(id,building_id,room_number,base_price,status) VALUES(1,1,'A1'," + rent + ",'OCCUPIED')");
            st.executeUpdate("INSERT INTO tenants(id,full_name,cccd) VALUES(1,'Khách mẫu','000000000001')");
            st.executeUpdate("INSERT INTO contracts(id,room_id,tenant_id,start_date,end_date,agreed_price,deposit_amount,num_occupants,status) VALUES(1,1,1,'"
                    + start + "','" + end + "'," + rent + "," + deposit + ",1,'ACTIVE')");
        }
    }

    private void reading(String month) {
        UtilityReading r = new UtilityReading();
        r.setRoomId(1); r.setBillingMonth(month);
        r.setOldElectric(0); r.setNewElectric(0);
        r.setOldWater(0); r.setNewWater(0);
        new BillingService().saveReading(r);
    }

    private void invoice(long total) throws Exception {
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             Statement st = conn.createStatement()) {
            st.executeUpdate("INSERT INTO invoices(id,contract_id,billing_month,room_fee,total_amount) VALUES(1,1,'2027-05',"
                    + total + "," + total + ")");
        }
    }

    @Test void proratesForEveryMonthLengthAndRequiresReading() throws Exception {
        String[] months = {"2027-02", "2028-02", "2027-04", "2027-05"};
        int[] lengths = {28, 29, 30, 31};
        long[] expected = {1_400_000, 1_500_000, 1_600_000, 1_700_000};
        for (int i = 0; i < months.length; i++) {
            String month = months[i];
            String start = month + "-15";
            String end = month + "-" + lengths[i];
            baseData(start, end, lengths[i] * 100_000L, 0);
            BillingService service = new BillingService();
            assertThrows(IllegalArgumentException.class, () -> service.generateInvoices("2027-2"));
            assertThrows(IllegalStateException.class, () -> service.generateInvoices(month));
            reading(month);
            assertEquals(1, service.generateInvoices(month));
            assertEquals(0, service.generateInvoices(month));
            Invoice inv = service.getInvoiceById(1);
            assertEquals(expected[i], inv.getRoomFee());
            assertEquals(expected[i] + 230_000, inv.getTotalAmount());
            assertEquals(0, service.generateInvoices("2027-01"));
            UtilityReading linked = new com.bhm.dao.UtilityReadingDao().findByRoomAndMonth(1, month);
            assertThrows(IllegalStateException.class, () -> service.saveReading(linked));
        }
    }

    @Test void paymentsPersistAndProtectInvoice() throws Exception {
        baseData("2027-05-01", "2027-05-31", 1_000_000, 0);
        invoice(1_000_000);
        BillingService service = new BillingService();
        service.recordPayment(1, 300_000, "Lần 1");
        service.recordPayment(1, 700_000, "Lần 2");
        assertEquals(2, new BillingService().getPaymentHistory(1).size());
        assertEquals("Lần 2", service.getPaymentHistory(1).get(1).note());
        assertEquals(Invoice.Status.PAID, service.getInvoiceById(1).getStatus());
        assertThrows(IllegalArgumentException.class, () -> service.recordPayment(1, 1));
        assertThrows(IllegalArgumentException.class, () -> service.updateExtraFee(1, -1));
        assertThrows(IllegalStateException.class, () -> service.deleteInvoice(1));
    }

    @Test void migratesOldPaidAmountsOnlyOnce() throws Exception {
        baseData("2027-05-01", "2027-05-31", 1_000_000, 0);
        invoice(1_000_000);
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             Statement st = conn.createStatement()) {
            st.executeUpdate("UPDATE invoices SET paid_amount=400000,status='PARTIAL',paid_date='2027-05-20' WHERE id=1");
        }
        DatabaseManager.resetInstance();
        assertEquals(400_000, new BillingService().getPaymentHistory(1).get(0).amount());
        assertEquals("MIGRATION", new BillingService().getPaymentHistory(1).get(0).source());
        DatabaseManager.resetInstance();
        assertEquals(1, new BillingService().getPaymentHistory(1).size());
    }

    @Test void backupIncludesCommittedWalAndRejectsInvalidRestore() throws Exception {
        baseData("2027-05-01", "2027-05-31", 1_000_000, 0);
        Path backupDir = Files.createDirectory(tempDir.resolve("backups"));
        try (Connection writer = DatabaseManager.getInstance().getConnection();
             Statement st = writer.createStatement()) {
            st.executeUpdate("INSERT INTO invoices(id,contract_id,billing_month,room_fee,total_amount) VALUES(1,1,'2027-05',1000000,1000000)");
            Path copy = new BackupService().backup(backupDir.toFile()).toPath();
            try (Connection saved = DriverManager.getConnection("jdbc:sqlite:" + copy);
                 Statement check = saved.createStatement();
                 ResultSet rs = check.executeQuery("SELECT COUNT(*) FROM invoices")) {
                assertTrue(rs.next());
                assertEquals(1, rs.getInt(1));
            }
        }
        Path invalid = Files.writeString(tempDir.resolve("invalid.db"), "not sqlite");
        assertThrows(Exception.class, () -> new BackupService().restore(invalid.toFile()));
        assertNotNull(new BillingService().getInvoiceById(1));
    }

    @Test void depositOffsetsCoverGreaterEqualAndSmallerDebt() throws Exception {
        long[] deposits = {2_000_000, 1_000_000, 400_000};
        long[] remaining = {0, 0, 600_000};
        for (int i = 0; i < deposits.length; i++) {
            baseData("2027-05-01", "2027-05-31", 1_000_000, deposits[i]);
            invoice(1_000_000);
            new ContractService().terminateContract(1, "Quyết toán mẫu");
            Invoice inv = new BillingService().getInvoiceById(1);
            assertEquals(1_000_000 - remaining[i], inv.getPaidAmount());
            assertEquals(remaining[i], inv.getRemaining());
            assertEquals("DEPOSIT_OFFSET", new BillingService().getPaymentHistory(1).get(0).source());
            assertEquals(remaining[i], new InvoiceDao().getTotalDebtByContract(1));
            assertTrue(new ContractService().getTerminationSettlement(1).isCompleted());
            assertEquals(0, new InvoiceDao().getMonthlyRevenue("2027-05"));
        }
    }

    @Test void completeDemoFlowSurvivesReopen() throws Exception {
        DatabaseManager.getInstance().clearAllData();
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             Statement st = conn.createStatement()) {
            st.executeUpdate("INSERT INTO buildings(id,name,address) VALUES(1,'Tòa mẫu','Địa chỉ mẫu')");
            st.executeUpdate("INSERT INTO rooms(id,building_id,room_number,base_price,status) VALUES(1,1,'A1',3100000,'AVAILABLE')");
            st.executeUpdate("INSERT INTO tenants(id,full_name,cccd) VALUES(1,'Khách mẫu','000000000001')");
        }
        Contract contract = new Contract();
        contract.setRoomId(1); contract.setTenantId(1);
        contract.setStartDate("2027-05-15"); contract.setEndDate("2027-05-31");
        contract.setAgreedPrice(3_100_000); contract.setDepositAmount(500_000);
        contract.setNumOccupants(1);
        new ContractService().createContract(contract);
        assertEquals(Room.Status.OCCUPIED, new com.bhm.dao.RoomDao().findById(1).getStatus());
        reading("2027-05");
        BillingService billing = new BillingService();
        assertEquals(1, billing.generateInvoices("2027-05"));
        billing.recordPayment(1, 200_000, "Lần đầu");
        assertEquals(1_730_000, new InvoiceDao().getTotalDebtByContract(1));
        new ContractService().terminateContract(1, "Đã đối soát mẫu");
        DatabaseManager.resetInstance();
        assertEquals(1_230_000, new InvoiceDao().getTotalDebtByContract(1));
        assertEquals(2, new BillingService().getPaymentHistory(1).size());
        assertEquals(Room.Status.AVAILABLE, new com.bhm.dao.RoomDao().findById(1).getStatus());
        assertTrue(new ContractService().getTerminationSettlement(1).isCompleted());
    }
}
