package com.bhm;

import com.bhm.config.DatabaseManager;
import com.bhm.model.*;
import com.bhm.service.ExcelImportService;
import org.junit.jupiter.api.*;

import java.io.File;
import java.nio.file.Files;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class ExcelImportTest {
    private static File tempDir;
    private final ExcelImportService service = new ExcelImportService();

    @BeforeAll
    public static void setup() throws Exception {
        tempDir = Files.createTempDirectory("bhm_excel_test").toFile();
        DatabaseManager.getInstance().clearAllData();
    }

    @AfterAll
    public static void cleanup() {
        DatabaseManager.getInstance().clearAllData();
        if (tempDir != null && tempDir.exists()) {
            for (File f : tempDir.listFiles()) f.delete();
            tempDir.delete();
        }
    }

    @Test
    @Order(1)
    public void testGenerateTemplates() throws Exception {
        File bFile = new File(tempDir, "buildings_template.xlsx");
        service.generateBuildingTemplate(bFile);
        assertTrue(bFile.exists() && bFile.length() > 0, "Building template should be created");

        File rFile = new File(tempDir, "rooms_template.xlsx");
        service.generateRoomTemplate(rFile);
        assertTrue(rFile.exists() && rFile.length() > 0, "Room template should be created");

        File tFile = new File(tempDir, "tenants_template.xlsx");
        service.generateTenantTemplate(tFile);
        assertTrue(tFile.exists() && tFile.length() > 0, "Tenant template should be created");

        File aFile = new File(tempDir, "assets_template.xlsx");
        service.generateAssetTemplate(aFile);
        assertTrue(aFile.exists() && aFile.length() > 0, "Asset template should be created");

        File oFile = new File(tempDir, "occupants_template.xlsx");
        service.generateOccupantTemplate(oFile);
        assertTrue(oFile.exists() && oFile.length() > 0, "Occupants template should be created");

        File cFile = new File(tempDir, "contracts_template.xlsx");
        service.generateContractTemplate(cFile);
        assertTrue(cFile.exists() && cFile.length() > 0, "Contracts template should be created");

        File rdFile = new File(tempDir, "readings_template.xlsx");
        service.generateReadingTemplate(rdFile);
        assertTrue(rdFile.exists() && rdFile.length() > 0, "Readings template should be created");
    }

    @Test
    @Order(2)
    public void testPreviewAndImportBuildings() throws Exception {
        File file = new File(tempDir, "buildings_template.xlsx");
        ExcelImportService.ImportPreview<Building> preview = service.previewBuildings(file);

        assertNotNull(preview);
        assertEquals(2, preview.getTotalRows(), "Template should have 2 sample buildings");
        assertEquals(2, preview.getValidCount(), "Both sample buildings should be valid");
        assertEquals(0, preview.getInvalidCount());

        ExcelImportService.ImportSummary summary = service.executeImportBuildings(preview.getRows());
        assertEquals(2, summary.getSuccess(), "Should successfully import 2 buildings");
        assertEquals(0, summary.getSkipped());

        // Re-previewing the same file should now detect existing buildings as invalid/duplicate
        ExcelImportService.ImportPreview<Building> dupPreview = service.previewBuildings(file);
        assertEquals(2, dupPreview.getInvalidCount(), "Both rows should now be detected as duplicates in DB");
    }

    @Test
    @Order(3)
    public void testPreviewAndImportRooms() throws Exception {
        File file = new File(tempDir, "rooms_template.xlsx");
        ExcelImportService.ImportPreview<Room> preview = service.previewRooms(file);

        assertNotNull(preview);
        assertEquals(4, preview.getTotalRows(), "Template should have 4 sample rooms");
        assertEquals(4, preview.getValidCount(), "All 4 sample rooms should be valid");

        ExcelImportService.ImportSummary summary = service.executeImportRooms(preview.getRows());
        assertEquals(4, summary.getSuccess(), "Should successfully import 4 rooms");

        // Duplicate room preview
        ExcelImportService.ImportPreview<Room> dupPreview = service.previewRooms(file);
        assertEquals(4, dupPreview.getInvalidCount(), "Imported rooms should be detected as duplicates");
    }

    @Test
    @Order(4)
    public void testPreviewAndImportTenants() throws Exception {
        File file = new File(tempDir, "tenants_template.xlsx");
        ExcelImportService.ImportPreview<Tenant> preview = service.previewTenants(file);

        assertNotNull(preview);
        assertEquals(3, preview.getTotalRows(), "Template should have 3 sample tenants");
        assertEquals(3, preview.getValidCount(), "All 3 sample tenants should be valid");

        // Verify CCCD and phone normalization
        Tenant t1 = preview.getRows().get(0).getData();
        assertEquals("000000000001", t1.getCccd(), "Leading zeros in CCCD should be preserved");
        assertEquals("0000000001", t1.getPhone(), "Leading zero in phone should be preserved");
        assertEquals("1995-03-15", t1.getBirthDate(), "Birth date should be converted to ISO format");

        ExcelImportService.ImportSummary summary = service.executeImportTenants(preview.getRows());
        assertEquals(3, summary.getSuccess(), "Should successfully import 3 tenants");
    }

    @Test
    @Order(5)
    public void testPreviewAndImportAssets() throws Exception {
        File file = new File(tempDir, "assets_template.xlsx");
        int targetRoomId = 1;

        ExcelImportService.ImportPreview<RoomAsset> preview = service.previewAssets(file, targetRoomId);
        assertNotNull(preview);
        assertEquals(5, preview.getTotalRows(), "Template should have 5 sample assets");
        assertEquals(5, preview.getValidCount(), "All 5 sample assets should be valid");

        ExcelImportService.ImportSummary summary = service.executeImportAssets(preview.getRows(), targetRoomId);
        assertEquals(5, summary.getSuccess(), "Should successfully import 5 assets");
    }

    @Test
    @Order(6)
    public void testNormalizationHelpers() {
        assertEquals("001095001234", ExcelImportService.normalizeCccd("001095001234"));
        assertEquals("001095001234", ExcelImportService.normalizeCccd("01095001234")); // 11 digits padded
        assertEquals("0901234567", ExcelImportService.normalizePhone("901234567")); // 9 digits starting with 9 padded
        assertEquals("0381234567", ExcelImportService.normalizePhone("381234567")); // 9 digits starting with 3 padded
    }

    @Test
    @Order(7)
    public void testPreviewAndImportOccupants() throws Exception {
        Contract c = new Contract();
        c.setRoomId(1);
        c.setTenantId(1);
        c.setStartDate("2026-01-01");
        c.setEndDate("2026-12-31");
        c.setAgreedPrice(3000000L);
        c.setDepositAmount(6000000L);
        c.setNumOccupants(2);
        c.setStatus(Contract.Status.ACTIVE);
        c.setNote("Test contract");
        new com.bhm.service.ContractService().createContract(c);

        File file = new File(tempDir, "occupants_template.xlsx");
        int targetContractId = 1;

        ExcelImportService.ImportPreview<RoomOccupant> preview = service.previewOccupants(file, targetContractId);
        assertNotNull(preview);
        assertEquals(2, preview.getTotalRows(), "Template should have 2 sample occupants");
        assertEquals(2, preview.getValidCount(), "All 2 sample occupants should be valid");

        ExcelImportService.ImportSummary summary = service.executeImportOccupants(preview.getRows(), targetContractId);
        assertEquals(2, summary.getSuccess(), "Should successfully import 2 occupants");
    }

    @Test
    @Order(8)
    public void testPreviewAndImportReadings() throws Exception {
        File file = new File(tempDir, "readings_template.xlsx");
        String month = "2026-11";

        ExcelImportService.ImportPreview<UtilityReading> preview = service.previewReadings(file, month);
        assertNotNull(preview);
        assertEquals(2, preview.getTotalRows(), "Template should have 2 sample readings");
        assertEquals(2, preview.getValidCount(), "All 2 sample readings should be valid");

        ExcelImportService.ImportSummary summary = service.executeImportReadings(preview.getRows());
        assertEquals(2, summary.getSuccess(), "Should successfully import 2 readings");
    }

    @Test
    @Order(9)
    public void testGenerateAllSamples() throws Exception {
        File dir = new File("mau_excel_import");
        SampleExcelGenerator.generateAll(dir);
        assertTrue(dir.exists() && dir.isDirectory(), "mau_excel_import dir should exist");
        File[] files = dir.listFiles((d, name) -> name.endsWith(".xlsx"));
        assertNotNull(files);
        assertEquals(7, files.length, "Should generate exactly 7 sample excel files");
    }

    @Test
    @Order(10)
    public void testEndToEndImportSequence() throws Exception {
        DatabaseManager.getInstance().clearAllData();
        File dir = new File("mau_excel_import");

        // 1. Tòa nhà (5 items)
        ExcelImportService.ImportPreview<Building> pBuildings = service.previewBuildings(new File(dir, "01_DanhSach_ToaNha.xlsx"));
        assertEquals(5, pBuildings.getTotalRows());
        assertEquals(5, pBuildings.getValidCount());
        ExcelImportService.ImportSummary sBuildings = service.executeImportBuildings(pBuildings.getRows());
        assertEquals(5, sBuildings.getSuccess());

        // 2. Căn hộ (40 items)
        ExcelImportService.ImportPreview<Room> pRooms = service.previewRooms(new File(dir, "02_DanhSach_CanHo.xlsx"));
        assertEquals(40, pRooms.getTotalRows());
        assertEquals(40, pRooms.getValidCount());
        ExcelImportService.ImportSummary sRooms = service.executeImportRooms(pRooms.getRows());
        assertEquals(40, sRooms.getSuccess());

        // 3. Cư dân (24 items)
        ExcelImportService.ImportPreview<Tenant> pTenants = service.previewTenants(new File(dir, "03_DanhSach_CuDan.xlsx"));
        assertEquals(24, pTenants.getTotalRows());
        assertEquals(24, pTenants.getValidCount());
        assertEquals("000000001001", pTenants.getRows().get(0).getData().getCccd());
        assertEquals("0900000101", pTenants.getRows().get(0).getData().getPhone());
        ExcelImportService.ImportSummary sTenants = service.executeImportTenants(pTenants.getRows());
        assertEquals(24, sTenants.getSuccess());

        // 4. Hợp đồng (20 items)
        ExcelImportService.ImportPreview<Contract> pContracts = service.previewContracts(new File(dir, "04_DanhSach_HopDong.xlsx"));
        assertEquals(20, pContracts.getTotalRows());
        assertEquals(20, pContracts.getValidCount());
        ExcelImportService.ImportSummary sContracts = service.executeImportContracts(pContracts.getRows());
        assertEquals(20, sContracts.getSuccess());

        // 5. Trang thiết bị cho phòng A101 (18 items)
        Room room101 = new com.bhm.dao.RoomDao().findByRoomNumber("A101");
        assertNotNull(room101);
        ExcelImportService.ImportPreview<RoomAsset> pAssets = service.previewAssets(new File(dir, "05_DanhSach_TrangThietBi.xlsx"), room101.getId());
        assertEquals(18, pAssets.getTotalRows());
        assertEquals(18, pAssets.getValidCount());
        ExcelImportService.ImportSummary sAssets = service.executeImportAssets(pAssets.getRows(), room101.getId());
        assertEquals(18, sAssets.getSuccess());

        // 6. Chọn 2 trong 8 người ở ghép mẫu cho hợp đồng căn A301
        List<ContractViewDTO> contracts = new com.bhm.dao.ContractDao().findAllViewDTOs();
        assertFalse(contracts.isEmpty());
        int sharedRoomContractId = contracts.stream()
                .filter(c -> "A301".equals(c.getRoomNumber()))
                .findFirst().orElseThrow().getContractId();
        ExcelImportService.ImportPreview<RoomOccupant> pOccupants = service.previewOccupants(new File(dir, "06_DanhSach_NguoiOGhep.xlsx"), sharedRoomContractId);
        assertEquals(8, pOccupants.getTotalRows());
        assertEquals(8, pOccupants.getValidCount());
        ExcelImportService.ImportSummary sOccupants = service.executeImportOccupants(pOccupants.getRows().subList(0, 2), sharedRoomContractId);
        assertEquals(2, sOccupants.getSuccess());

        // 7. Chốt chỉ số điện nước (40 items, hai kỳ)
        ExcelImportService.ImportPreview<UtilityReading> pReadings = service.previewReadings(new File(dir, "07_DanhSach_ChiSoDienNuoc.xlsx"), "2026-11");
        assertEquals(40, pReadings.getTotalRows());
        assertEquals(40, pReadings.getValidCount());
        ExcelImportService.ImportSummary sReadings = service.executeImportReadings(pReadings.getRows());
        assertEquals(40, sReadings.getSuccess());

        // Clean up database so it remains 100% empty for user testing
        DatabaseManager.getInstance().clearAllData();
    }
}
