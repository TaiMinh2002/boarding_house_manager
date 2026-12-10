package com.bhm;

import com.bhm.config.DatabaseManager;
import com.bhm.config.ThemeManager;
import com.bhm.dao.SettingDao;
import com.bhm.model.DashboardStats;
import com.bhm.model.InvoiceDetailDTO;
import com.bhm.service.BackupService;
import com.bhm.service.BillingService;
import com.bhm.service.DashboardService;
import com.bhm.service.ExportService;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.*;

import java.io.File;
import java.io.FileInputStream;
import java.nio.file.Files;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class Stage3Test {

    private final DashboardService dashboardService = new DashboardService();
    private final ExportService exportService = new ExportService();
    private final BackupService backupService = new BackupService();
    private final BillingService billingService = new BillingService();
    private final SettingDao settingDao = new SettingDao();

    @BeforeAll
    public static void setup() {
        DatabaseManager.getInstance().clearAllData();
        DatabaseManager.getInstance().seedDemoData();
    }

    @AfterAll
    public static void tearDown() {
        DatabaseManager.getInstance().clearAllData();
    }

    @Test
    @Order(1)
    public void testDashboardStats() {
        DashboardStats stats = dashboardService.getStats();
        assertNotNull(stats);
        assertTrue(stats.getTotalRooms() >= 8, "Expected at least 8 rooms");
        assertTrue(stats.getOccupancyRate() >= 0 && stats.getOccupancyRate() <= 100);

        List<InvoiceDetailDTO> unpaid = dashboardService.getUnpaidInvoices();
        assertNotNull(unpaid);

        assertNotNull(dashboardService.getExpiringSoon());
    }

    @Test
    @Order(2)
    public void testExportInvoicePdf() throws Exception {
        List<InvoiceDetailDTO> invoices = billingService.getInvoicesByMonth("2026-10");
        assertFalse(invoices.isEmpty(), "Should have seed invoices for 2026-10");

        InvoiceDetailDTO inv = invoices.get(0);
        File tempPdf = File.createTempFile("test_invoice_", ".pdf");
        tempPdf.deleteOnExit();

        exportService.exportInvoicePdf(inv, tempPdf);

        assertTrue(tempPdf.exists(), "PDF file must exist");
        assertTrue(tempPdf.length() > 2000, "PDF file must be non-empty and have content (size: " + tempPdf.length() + ")");
    }

    @Test
    @Order(3)
    public void testExportYearlyRevenueExcel() throws Exception {
        File tempXlsx = File.createTempFile("test_revenue_", ".xlsx");
        tempXlsx.deleteOnExit();

        exportService.exportMonthlyRevenueExcel(2026, tempXlsx);

        assertTrue(tempXlsx.exists(), "Excel file must exist");
        assertTrue(tempXlsx.length() > 3000, "Excel file must be valid (size: " + tempXlsx.length() + ")");

        // Read with POI and verify sheet structure
        try (FileInputStream fis = new FileInputStream(tempXlsx);
             Workbook wb = new XSSFWorkbook(fis)) {
            Sheet sheet = wb.getSheet("Doanh Thu 2026");
            assertNotNull(sheet, "Sheet 'Doanh Thu 2026' must exist");
            assertEquals("BÁO CÁO DOANH THU & CÔNG NỢ NĂM 2026", sheet.getRow(0).getCell(0).getStringCellValue());
            // Header at row 3
            assertEquals("Tháng", sheet.getRow(3).getCell(0).getStringCellValue());
            // 12 months data + 1 total row = row 4 to row 16
            assertNotNull(sheet.getRow(16));
            assertEquals("TỔNG CẢ NĂM", sheet.getRow(16).getCell(0).getStringCellValue());
        }
    }

    @Test
    @Order(4)
    public void testSettingsUpdate() {
        settingDao.upsert("electric_unit_price", "4000");
        settingDao.upsert("wifi_fee", "120000");

        assertEquals("4000", settingDao.findValue("electric_unit_price"));
        assertEquals("120000", settingDao.findValue("wifi_fee"));

        // Reset to original default
        settingDao.upsert("electric_unit_price", "3800");
        settingDao.upsert("wifi_fee", "100000");
    }

    @Test
    @Order(5)
    public void testThemeToggleAndSave() {
        ThemeManager.applyDark();
        assertTrue(ThemeManager.isDark());
        assertEquals("DARK", settingDao.findValue("app_theme"));

        ThemeManager.applyLight();
        assertFalse(ThemeManager.isDark());
        assertEquals("LIGHT", settingDao.findValue("app_theme"));
    }

    @Test
    @Order(6)
    public void testBackupAndRestore() throws Exception {
        File tempDir = Files.createTempDirectory("bhm_backup_test").toFile();
        tempDir.deleteOnExit();

        // 1. Backup
        File backupFile = backupService.backup(tempDir);
        assertTrue(backupFile.exists());
        assertTrue(backupFile.length() > 10000, "Backup file should contain data");

        // 2. Restore
        backupService.restore(backupFile);

        // Verify restored DB is functional
        DashboardStats stats = dashboardService.getStats();
        assertNotNull(stats);
        assertTrue(stats.getTotalRooms() >= 8);
    }
}
