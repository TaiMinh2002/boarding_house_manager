package com.bhm;

import com.bhm.config.DatabaseManager;
import com.bhm.model.*;
import com.bhm.service.BillingService;
import com.bhm.service.ContractService;
import com.bhm.service.RoomService;
import com.bhm.service.TenantService;
import org.junit.jupiter.api.*;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class Stage2Test {

    private final ContractService contractService = new ContractService();
    private final BillingService billingService = new BillingService();
    private final RoomService roomService = new RoomService();
    private final TenantService tenantService = new TenantService();

    @BeforeAll
    public static void setup() throws Exception {
        DatabaseManager.getInstance().clearAllData();
        DatabaseManager.getInstance().seedDemoData();
        cleanTestData();
    }

    @AfterAll
    public static void cleanup() throws Exception {
        cleanTestData();
    }

    private static void cleanTestData() throws Exception {
        try (java.sql.Connection conn = DatabaseManager.getInstance().getConnection();
             java.sql.Statement st = conn.createStatement()) {
            st.execute("DELETE FROM payment_records WHERE invoice_id IN (SELECT id FROM invoices WHERE billing_month = '2026-11')");
            st.execute("DELETE FROM invoice_adjustments WHERE invoice_id IN (SELECT id FROM invoices WHERE billing_month = '2026-11')");
            st.execute("DELETE FROM termination_settlements WHERE contract_id IN (SELECT id FROM contracts WHERE room_id IN (SELECT id FROM rooms WHERE room_number = '202'))");
            st.execute("DELETE FROM invoices WHERE contract_id IN (SELECT id FROM contracts WHERE room_id IN (SELECT id FROM rooms WHERE room_number = '202'))");
            st.execute("DELETE FROM invoices WHERE billing_month = '2026-11'");
            st.execute("DELETE FROM utility_readings WHERE billing_month = '2026-11'");
            st.execute("DELETE FROM contracts WHERE room_id IN (SELECT id FROM rooms WHERE room_number = '202')");
            st.execute("UPDATE rooms SET status = 'AVAILABLE' WHERE room_number = '202'");
        }
    }

    @Test
    @Order(1)
    public void testCreateContractTransactionAndRoomStatusChange() throws Exception {
        // Room 202 is AVAILABLE in seed data
        Room room202 = roomService.getAllRooms().stream()
            .filter(r -> "202".equals(r.getRoomNumber()))
            .findFirst().orElseThrow();
        assertEquals(Room.Status.AVAILABLE, room202.getStatus());

        List<Tenant> tenants = tenantService.getAllTenants();
        assertFalse(tenants.isEmpty());
        Tenant tenant = tenants.get(0);

        Contract c = new Contract();
        c.setRoomId(room202.getId());
        c.setTenantId(tenant.getId());
        c.setStartDate("2026-11-01");
        c.setEndDate("2027-10-31");
        c.setAgreedPrice(4000000L);
        c.setDepositAmount(8000000L);
        c.setNumOccupants(2);
        c.setNote("Test hợp đồng phòng 202");

        contractService.createContract(c);

        // Verify room 202 is now OCCUPIED
        Room updatedRoom = roomService.getRoomById(room202.getId());
        assertEquals(Room.Status.OCCUPIED, updatedRoom.getStatus(), "Room should transition to OCCUPIED");

        // Attempting to create another contract on room 202 should fail
        Contract dup = new Contract();
        dup.setRoomId(room202.getId());
        dup.setTenantId(tenant.getId());
        dup.setStartDate("2026-11-01");
        dup.setEndDate("2027-10-31");
        dup.setAgreedPrice(4000000L);
        dup.setDepositAmount(8000000L);
        dup.setNumOccupants(2);

        assertThrows(IllegalStateException.class, () -> contractService.createContract(dup));
    }

    @Test
    @Order(2)
    public void testRenewContract() throws Exception {
        List<ContractViewDTO> active = contractService.getActiveContracts();
        ContractViewDTO dto = active.stream()
            .filter(c -> "202".equals(c.getRoomNumber()))
            .findFirst().orElseThrow();

        // Renew with new end date and higher price
        contractService.renewContract(dto.getContractId(), "2028-10-31", 4500000L);

        Contract updated = contractService.getContractById(dto.getContractId());
        assertEquals("2028-10-31", updated.getEndDate());
        assertEquals(4500000L, updated.getAgreedPrice());
    }

    @Test
    @Order(3)
    public void testUtilityReadingValidationAndPrefill() {
        String testMonth = "2026-11";
        List<UtilityReadingViewDTO> readings = billingService.getReadingViewsByMonth(testMonth);
        assertFalse(readings.isEmpty());

        // Room 101 had 2026-10 new_electric=1285, new_water=52
        UtilityReadingViewDTO r101 = readings.stream()
            .filter(r -> "101".equals(r.getRoomNumber()))
            .findFirst().orElseThrow();

        assertEquals(1285.0, r101.getOldElectric(), 0.01, "Old electric should be prefilled from last month");
        assertEquals(52.0, r101.getOldWater(), 0.01, "Old water should be prefilled from last month");

        // Saving with new < old should throw IllegalArgumentException
        UtilityReading invalidReading = new UtilityReading();
        invalidReading.setRoomId(r101.getRoomId());
        invalidReading.setBillingMonth(testMonth);
        invalidReading.setOldElectric(1285.0);
        invalidReading.setNewElectric(1200.0); // smaller!
        invalidReading.setOldWater(52.0);
        invalidReading.setNewWater(55.0);

        assertThrows(IllegalArgumentException.class, () -> billingService.saveReading(invalidReading));

        // Saving valid reading
        UtilityReading validReading = new UtilityReading();
        validReading.setRoomId(r101.getRoomId());
        validReading.setBillingMonth(testMonth);
        validReading.setOldElectric(1285.0);
        validReading.setNewElectric(1350.0); // +65 kWh
        validReading.setOldWater(52.0);
        validReading.setNewWater(58.0);    // +6 m3
        validReading.setRecordedDate("2026-11-20");

        billingService.saveReading(validReading);

        // Verify it was recorded
        List<UtilityReadingViewDTO> refreshed = billingService.getReadingViewsByMonth(testMonth);
        UtilityReadingViewDTO r101Updated = refreshed.stream()
            .filter(r -> "101".equals(r.getRoomNumber()))
            .findFirst().orElseThrow();
        assertTrue(r101Updated.isRecorded());
        assertEquals(1350.0, r101Updated.getNewElectric(), 0.01);
    }

    @Test
    @Order(4)
    public void testGenerateInvoicesFormula() throws Exception {
        String month = "2026-11";
        IllegalStateException missing = assertThrows(IllegalStateException.class,
                () -> billingService.generateInvoices(month));
        assertTrue(missing.getMessage().contains("201"));
        for (UtilityReadingViewDTO view : billingService.getReadingViewsByMonth(month)) {
            if (view.isRecorded()) continue;
            UtilityReading reading = new UtilityReading();
            reading.setRoomId(view.getRoomId());
            reading.setBillingMonth(month);
            reading.setOldElectric(view.getOldElectric());
            reading.setNewElectric(view.getOldElectric() + 10);
            reading.setOldWater(view.getOldWater());
            reading.setNewWater(view.getOldWater() + 2);
            billingService.saveReading(reading);
        }
        int generated = billingService.generateInvoices(month);
        assertTrue(generated > 0, "Should generate invoices for active contracts in 2026-11");

        List<InvoiceDetailDTO> invoices = billingService.getInvoicesByMonth(month);
        assertFalse(invoices.isEmpty());

        // Room 101 check:
        // Room fee = 3,000,000
        // Elec fee = 65 * 3800 = 247,000
        // Water fee = 6 * 25000 = 150,000
        // Service fee = 100,000 + (30,000 + 100,000) * 2 = 360,000
        // Total = 3,000,000 + 247,000 + 150,000 + 360,000 = 3,757,000
        InvoiceDetailDTO inv101 = invoices.stream()
            .filter(i -> "101".equals(i.getRoomNumber()))
            .findFirst().orElseThrow();

        assertEquals(3000000L, inv101.getRoomFee());
        assertEquals(247000L, inv101.getElectricFee());
        assertEquals(150000L, inv101.getWaterFee());
        assertEquals(360000L, inv101.getServiceFee());
        assertEquals(3757000L, inv101.getTotalAmount());
        assertEquals("UNPAID", inv101.getStatus());
        assertEquals(0L, inv101.getPaidAmount());
        assertEquals(3757000L, inv101.getRemaining());
    }

    @Test
    @Order(5)
    public void testPaymentAndExtraFee() throws Exception {
        String month = "2026-11";
        InvoiceDetailDTO inv = billingService.getInvoicesByMonth(month).stream()
            .filter(i -> "101".equals(i.getRoomNumber()))
            .findFirst().orElseThrow();

        // 1. Partial payment: pay 2,000,000 đ
        billingService.recordPayment(inv.getInvoiceId(), 2000000L);
        Invoice partialInv = billingService.getInvoiceById(inv.getInvoiceId());
        assertEquals(Invoice.Status.PARTIAL, partialInv.getStatus());
        assertEquals(2000000L, partialInv.getPaidAmount());
        assertEquals(1757000L, partialInv.getRemaining());

        // 2. Extra fee adjustment: add 50,000 đ extra fee
        billingService.updateExtraFee(inv.getInvoiceId(), 50000L);
        Invoice updatedExtra = billingService.getInvoiceById(inv.getInvoiceId());
        assertEquals(3757000L + 50000L, updatedExtra.getTotalAmount());
        assertEquals(50000L, updatedExtra.getExtraFee());

        // 3. Complete payment for remaining
        long remaining = updatedExtra.getRemaining();
        billingService.recordPayment(inv.getInvoiceId(), remaining);
        Invoice paidInv = billingService.getInvoiceById(inv.getInvoiceId());
        assertEquals(Invoice.Status.PAID, paidInv.getStatus());
        assertNotNull(paidInv.getPaidDate());
        assertEquals(0L, paidInv.getRemaining());
    }

    @Test
    @Order(6)
    public void testTerminateContractAndSettlement() throws Exception {
        List<ContractViewDTO> active = contractService.getActiveContracts();
        ContractViewDTO target = active.stream()
            .filter(c -> "202".equals(c.getRoomNumber()))
            .findFirst().orElseThrow();

        // Settlement đối soát
        TerminationSettlementDTO settlement = contractService.getTerminationSettlement(target.getContractId());
        assertNotNull(settlement);
        assertEquals("202", settlement.getRoomNumber());
        assertEquals(8000000L, settlement.getDepositAmount());

        // Terminate
        contractService.terminateContract(target.getContractId());

        Contract termContract = contractService.getContractById(target.getContractId());
        assertEquals(Contract.Status.TERMINATED, termContract.getStatus());

        // Verify room 202 is back to AVAILABLE
        Room room202 = roomService.getAllRooms().stream()
            .filter(r -> "202".equals(r.getRoomNumber()))
            .findFirst().orElseThrow();
        assertEquals(Room.Status.AVAILABLE, room202.getStatus(), "Room should transition back to AVAILABLE");
    }
}
