package com.bhm;

import com.bhm.config.DatabaseManager;
import com.bhm.dao.SettingDao;
import com.bhm.model.Room;
import com.bhm.model.Tenant;
import com.bhm.service.RoomService;
import com.bhm.service.TenantService;
import org.junit.jupiter.api.*;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class Stage1Test {

    @BeforeAll
    public static void setup() {
        DatabaseManager.getInstance().clearAllData();
        DatabaseManager.getInstance().seedDemoData();
    }

    @Test
    @Order(1)
    public void testDatabaseConnectionAndForeignKeyPragma() throws Exception {
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("PRAGMA foreign_keys")) {
            assertTrue(rs.next(), "PRAGMA query should return a row");
            assertEquals(1, rs.getInt(1), "PRAGMA foreign_keys should be 1 (ON)");
        }
    }

    @Test
    @Order(2)
    public void testSettingsLoaded() {
        SettingDao settingDao = new SettingDao();
        Map<String, String> settings = settingDao.findAllAsMap();
        assertNotNull(settings);
        assertEquals("3800", settings.get("electric_unit_price"));
        assertEquals("BY_METER", settings.get("water_calc_mode"));
        assertEquals("25000", settings.get("water_unit_price"));
        assertEquals("100000", settings.get("wifi_fee"));
        assertEquals("30000", settings.get("trash_fee"));
        assertEquals("100000", settings.get("parking_fee"));
        assertEquals("LIGHT", settings.get("app_theme"));
    }

    @Test
    @Order(3)
    public void testSeedRooms() {
        RoomService roomService = new RoomService();
        List<Room> rooms = roomService.getAllRooms();
        assertNotNull(rooms);
        assertTrue(rooms.size() >= 8, "Expected at least 8 seed rooms, got: " + rooms.size());

        List<Room> available = roomService.getAvailableRooms();
        assertFalse(available.isEmpty(), "Expected some AVAILABLE rooms");
    }

    @Test
    @Order(4)
    public void testRoomCrudAndValidation() throws Exception {
        RoomService roomService = new RoomService();
        Room r = new Room(0, "999", 9, 30.0, 5000000L, 2, Room.Status.AVAILABLE, "Test phòng mới");
        roomService.addRoom(r);

        // Verify inserted
        List<Room> all = roomService.getAllRooms();
        Room inserted = all.stream().filter(x -> "999".equals(x.getRoomNumber())).findFirst().orElse(null);
        assertNotNull(inserted, "Room 999 should exist");

        // Duplicate room number should fail
        Room dup = new Room(0, "999", 9, 30.0, 5000000L, 2, Room.Status.AVAILABLE, "Trùng");
        assertThrows(IllegalArgumentException.class, () -> roomService.addRoom(dup));

        // Update
        inserted.setBasePrice(5500000L);
        inserted.setNote("Đã cập nhật giá");
        roomService.updateRoom(inserted);

        Room updated = roomService.getRoomById(inserted.getId());
        assertEquals(5500000L, updated.getBasePrice());

        // Delete
        roomService.deleteRoom(inserted.getId());
        assertNull(roomService.getRoomById(inserted.getId()));
    }

    @Test
    @Order(5)
    public void testPreventDeleteOccupiedRoom() {
        RoomService roomService = new RoomService();
        List<Room> all = roomService.getAllRooms();
        // Room 101 has active contract
        Room room101 = all.stream().filter(r -> "101".equals(r.getRoomNumber())).findFirst().orElse(null);
        assertNotNull(room101);
        Exception ex = assertThrows(Exception.class, () -> roomService.deleteRoom(room101.getId()));
        assertTrue(ex.getMessage().contains("hợp đồng"), "Error should mention active contract: " + ex.getMessage());
    }

    @Test
    @Order(6)
    public void testSeedTenants() {
        TenantService tenantService = new TenantService();
        List<Tenant> tenants = tenantService.getAllTenants();
        assertNotNull(tenants);
        assertTrue(tenants.size() >= 5, "Expected at least 5 seed tenants, got: " + tenants.size());

        List<Object[]> withRoom = tenantService.getAllTenantsWithRoom();
        assertEquals(tenants.size(), withRoom.size());
    }

    @Test
    @Order(7)
    public void testTenantCrudAndValidation() throws Exception {
        TenantService tenantService = new TenantService();
        Tenant t = new Tenant(0, "Lê Thị Thảo", "001095123999", "0987654321", "1999-09-09", "Đà Nẵng", "43A-99999", null);
        tenantService.addTenant(t);

        List<Tenant> search = tenantService.searchTenants("Thảo");
        assertFalse(search.isEmpty(), "Should find Lê Thị Thảo");
        Tenant inserted = search.get(0);

        // Duplicate CCCD should fail
        Tenant dup = new Tenant(0, "Người Khác", "001095123999", "0981112222", "1995-01-01", "Huế", "", null);
        assertThrows(IllegalArgumentException.class, () -> tenantService.addTenant(dup));

        // Invalid CCCD format
        Tenant invalidCccd = new Tenant(0, "Test", "123", "0981112222", "1995-01-01", "Huế", "", null);
        assertThrows(IllegalArgumentException.class, () -> tenantService.addTenant(invalidCccd));

        // Update
        inserted.setPhone("0977665544");
        tenantService.updateTenant(inserted);
        assertEquals("0977665544", tenantService.getTenantById(inserted.getId()).getPhone());

        // Delete
        tenantService.deleteTenant(inserted.getId());
        assertNull(tenantService.getTenantById(inserted.getId()));
    }
}
