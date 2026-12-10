package com.bhm;

import com.bhm.config.DatabaseManager;
import com.bhm.model.Building;
import com.bhm.model.Room;
import com.bhm.model.RoomAsset;
import com.bhm.model.RoomOccupant;
import com.bhm.service.BuildingService;
import com.bhm.service.RoomAssetService;
import com.bhm.service.RoomOccupantService;
import com.bhm.service.RoomService;
import org.junit.jupiter.api.*;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class ChungCuMiniTest {

    @BeforeAll
    public static void setup() {
        DatabaseManager.getInstance().clearAllData();
        DatabaseManager.getInstance().seedDemoData();
    }

    @Test
    @Order(1)
    public void testSeedBuildingsLoaded() {
        BuildingService service = new BuildingService();
        List<Building> list = service.getAllBuildings();
        assertNotNull(list);
        assertEquals(2, list.size(), "Nên có 2 tòa nhà mẫu trong seed");
        Building b1 = list.stream().filter(b -> b.getId() == 1).findFirst().orElse(null);
        assertNotNull(b1);
        assertEquals("Tòa A (Sky Garden)", b1.getName());
        assertTrue(b1.getRoomCount() > 0, "Tòa A phải có căn hộ trực thuộc");
    }

    @Test
    @Order(2)
    public void testBuildingCrudAndValidation() throws Exception {
        BuildingService service = new BuildingService();
        Building b = new Building(0, "Tòa C (Thảo Điền)", "789 Mai Chí Thọ, TP. Thủ Đức", 6, "Tòa nhà ven sông");
        service.addBuilding(b);

        List<Building> all = service.getAllBuildings();
        Building inserted = all.stream().filter(x -> "Tòa C (Thảo Điền)".equals(x.getName())).findFirst().orElse(null);
        assertNotNull(inserted);
        assertEquals(6, inserted.getFloors());

        // Duplicate name should fail
        Building dup = new Building(0, "Tòa C (Thảo Điền)", "Khác", 3, "");
        assertThrows(IllegalArgumentException.class, () -> service.addBuilding(dup));

        // Update
        inserted.setDescription("Đã cập nhật mô tả");
        service.updateBuilding(inserted);
        Building updated = service.getBuildingById(inserted.getId());
        assertEquals("Đã cập nhật mô tả", updated.getDescription());

        // Delete (since it has 0 rooms)
        service.deleteBuilding(inserted.getId());
        assertNull(service.getBuildingById(inserted.getId()));
    }

    @Test
    @Order(3)
    public void testPreventDeleteBuildingWithRooms() {
        BuildingService service = new BuildingService();
        // Building 1 has rooms
        Exception ex = assertThrows(Exception.class, () -> service.deleteBuilding(1));
        assertTrue(ex.getMessage().contains("Không thể xóa tòa nhà"), "Lỗi phải nhắc nhở không thể xóa tòa đang có căn hộ");
    }

    @Test
    @Order(4)
    public void testRoomWithBuildingAndType() throws Exception {
        RoomService roomService = new RoomService();
        Room r = new Room(0, 1, "A909", "PENTHOUSE", 9, 85.0, 15000000L, 6, Room.Status.AVAILABLE, "Penthouse cao cấp");
        roomService.addRoom(r);

        List<Room> all = roomService.getAllRooms();
        Room inserted = all.stream().filter(x -> "A909".equals(x.getRoomNumber())).findFirst().orElse(null);
        assertNotNull(inserted);
        assertEquals(1, inserted.getBuildingId());
        assertEquals("PENTHOUSE", inserted.getRoomType());
        assertEquals("Penthouse", inserted.getRoomTypeLabel());
        assertEquals("Tòa A (Sky Garden)", inserted.getBuildingName());

        // Clean up
        roomService.deleteRoom(inserted.getId());
    }

    @Test
    @Order(5)
    public void testRoomAssetsCrud() throws Exception {
        RoomAssetService assetService = new RoomAssetService();
        List<RoomAsset> room1Assets = assetService.getAssetsByRoomId(1);
        assertFalse(room1Assets.isEmpty(), "Căn hộ 101 phải có tài sản mẫu");

        // Add new asset
        RoomAsset a = new RoomAsset(0, 1, "Máy hút mùi Sunhouse", 1, RoomAsset.Condition.TOT, "Bảo hành 2 năm");
        assetService.addAsset(a);

        List<RoomAsset> afterAdd = assetService.getAssetsByRoomId(1);
        RoomAsset found = afterAdd.stream().filter(x -> "Máy hút mùi Sunhouse".equals(x.getAssetName())).findFirst().orElse(null);
        assertNotNull(found);
        assertEquals(RoomAsset.Condition.TOT, found.getCondition());

        // Update asset
        found.setCondition(RoomAsset.Condition.KHA);
        found.setNote("Đã qua sử dụng 6 tháng");
        assetService.updateAsset(found);
        RoomAsset updated = assetService.getAssetById(found.getId());
        assertEquals(RoomAsset.Condition.KHA, updated.getCondition());

        // Delete asset
        assetService.deleteAsset(found.getId());
        assertNull(assetService.getAssetById(found.getId()));
    }

    @Test
    @Order(6)
    public void testRoomOccupantsCrudAndValidation() throws Exception {
        RoomOccupantService occService = new RoomOccupantService();
        List<RoomOccupant> contract1Occs = occService.getOccupantsByContractId(1);
        assertFalse(contract1Occs.isEmpty(), "Hợp đồng 1 phải có người ở ghép mẫu");

        // Add new occupant
        RoomOccupant occ = new RoomOccupant(0, 1, "Lê Thị Thảo", "001099887766", "0988776655", "Em gái", "29C1-88888");
        occService.addOccupant(occ);

        List<RoomOccupant> afterAdd = occService.getOccupantsByContractId(1);
        RoomOccupant found = afterAdd.stream().filter(x -> "Lê Thị Thảo".equals(x.getFullName())).findFirst().orElse(null);
        assertNotNull(found);

        // Invalid CCCD should fail
        RoomOccupant invalid = new RoomOccupant(0, 1, "Sai CCCD", "12345", "0900000000", "Bạn", "");
        assertThrows(IllegalArgumentException.class, () -> occService.addOccupant(invalid));

        // Update occupant
        found.setRelationship("Chị gái");
        occService.updateOccupant(found);
        RoomOccupant updated = occService.getOccupantById(found.getId());
        assertEquals("Chị gái", updated.getRelationship());

        // Delete occupant
        occService.deleteOccupant(found.getId());
        assertNull(occService.getOccupantById(found.getId()));
    }

    @Test
    @Order(7)
    public void testGenerateRoomsForBuilding() throws Exception {
        BuildingService service = new BuildingService();
        RoomService roomService = new RoomService();

        // 1. Create a building with 3 floors
        Building b = new Building(0, "Tòa Test Auto-Gen", "123 Cầu Giấy", 3, "Test tự động tạo phòng");
        service.addBuilding(b);
        assertTrue(b.getId() > 0, "ID tòa nhà phải được gán sau khi thêm");

        // 2. Generate 4 rooms per floor with prefix "GEN-"
        int created = service.generateRoomsForBuilding(
            b.getId(),
            3,
            4,
            4500000L,
            28.5,
            "1 Phòng ngủ",
            "GEN-"
        );
        assertEquals(12, created, "Phải tạo 12 căn hộ (3 tầng x 4 căn)");

        // 3. Verify in database
        Building reloaded = service.getBuildingById(b.getId());
        assertEquals(12, reloaded.getRoomCount(), "Số căn hộ của tòa nhà phải cập nhật là 12");

        List<Room> allRooms = roomService.getAllRooms();
        Room r101 = allRooms.stream().filter(r -> "GEN-101".equals(r.getRoomNumber())).findFirst().orElse(null);
        assertNotNull(r101, "Căn hộ GEN-101 phải tồn tại");
        assertEquals(1, r101.getFloor());
        assertEquals(4500000L, r101.getBasePrice());
        assertEquals(28.5, r101.getAreaSqm());
        assertEquals("1PN", r101.getRoomType());
        assertEquals(Room.Status.AVAILABLE, r101.getStatus());

        Room r304 = allRooms.stream().filter(r -> "GEN-304".equals(r.getRoomNumber())).findFirst().orElse(null);
        assertNotNull(r304, "Căn hộ GEN-304 phải tồn tại");
        assertEquals(3, r304.getFloor());

        // 4. Test duplicate prevention
        Exception dupEx = assertThrows(IllegalArgumentException.class, () ->
            service.generateRoomsForBuilding(b.getId(), 3, 4, 4500000L, 28.5, "Studio", "GEN-")
        );
        assertTrue(dupEx.getMessage().contains("đã tồn tại trong hệ thống"), "Thông báo lỗi phải cảnh báo mã căn trùng");

        // 5. Cleanup
        for (int f = 1; f <= 3; f++) {
            for (int r = 1; r <= 4; r++) {
                String rn = String.format("GEN-%d%02d", f, r);
                Room room = allRooms.stream().filter(x -> rn.equals(x.getRoomNumber())).findFirst().orElse(null);
                if (room != null) roomService.deleteRoom(room.getId());
            }
        }
        service.deleteBuilding(b.getId());
    }
}
