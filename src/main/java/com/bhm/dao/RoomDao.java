package com.bhm.dao;

import com.bhm.config.DatabaseManager;
import com.bhm.model.Room;

import java.sql.*;
import java.util.*;

public class RoomDao {
    private final DatabaseManager db = DatabaseManager.getInstance();

    private Room map(ResultSet rs) throws SQLException {
        Integer buildingId = null;
        try {
            int bId = rs.getInt("building_id");
            if (!rs.wasNull()) buildingId = bId;
        } catch (SQLException ignored) {}

        String roomType = "STUDIO";
        try {
            String rt = rs.getString("room_type");
            if (rt != null && !rt.isEmpty()) roomType = rt;
        } catch (SQLException ignored) {}

        Room room = new Room(
            rs.getInt("id"),
            buildingId,
            rs.getString("room_number"),
            roomType,
            rs.getInt("floor"),
            rs.getDouble("area_m2"),
            rs.getLong("base_price"),
            rs.getInt("max_occupants"),
            Room.Status.valueOf(rs.getString("status")),
            rs.getString("note")
        );

        try {
            String bName = rs.getString("building_name");
            if (bName != null) room.setBuildingName(bName);
        } catch (SQLException ignored) {}

        return room;
    }

    public List<Room> findAll() {
        List<Room> list = new ArrayList<>();
        String sql = """
            SELECT r.*, b.name AS building_name
            FROM rooms r
            LEFT JOIN buildings b ON r.building_id = b.id
            ORDER BY b.name, r.floor, r.room_number
        """;
        try (Connection c = db.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) { throw new RuntimeException(e); }
        return list;
    }

    public Room findById(int id) {
        String sql = """
            SELECT r.*, b.name AS building_name
            FROM rooms r
            LEFT JOIN buildings b ON r.building_id = b.id
            WHERE r.id = ?
        """;
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public List<Room> findByBuildingId(int buildingId) {
        List<Room> list = new ArrayList<>();
        String sql = """
            SELECT r.*, b.name AS building_name
            FROM rooms r
            LEFT JOIN buildings b ON r.building_id = b.id
            WHERE r.building_id = ?
            ORDER BY r.floor, r.room_number
        """;
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, buildingId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return list;
    }

    public List<Room> findByStatus(Room.Status status) {
        List<Room> list = new ArrayList<>();
        String sql = """
            SELECT r.*, b.name AS building_name
            FROM rooms r
            LEFT JOIN buildings b ON r.building_id = b.id
            WHERE r.status = ?
            ORDER BY b.name, r.floor, r.room_number
        """;
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, status.name());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return list;
    }

    public List<Room> findAvailable() { return findByStatus(Room.Status.AVAILABLE); }

    public int insert(Room room) {
        String sql = "INSERT INTO rooms(building_id, room_number, room_type, floor, area_m2, base_price, max_occupants, status, note) VALUES(?,?,?,?,?,?,?,?,?)";
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            if (room.getBuildingId() != null && room.getBuildingId() > 0) {
                ps.setInt(1, room.getBuildingId());
            } else {
                ps.setNull(1, Types.INTEGER);
            }
            ps.setString(2, room.getRoomNumber());
            ps.setString(3, room.getRoomType() != null ? room.getRoomType() : "STUDIO");
            ps.setInt(4, room.getFloor());
            ps.setDouble(5, room.getAreaSqm());
            ps.setLong(6, room.getBasePrice());
            ps.setInt(7, room.getMaxOccupants());
            ps.setString(8, room.getStatus().name());
            ps.setString(9, room.getNote() == null ? "" : room.getNote());
            ps.executeUpdate();
            try (ResultSet gk = ps.getGeneratedKeys()) { return gk.next() ? gk.getInt(1) : -1; }
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public boolean update(Room room) {
        String sql = "UPDATE rooms SET building_id=?, room_number=?, room_type=?, floor=?, area_m2=?, base_price=?, max_occupants=?, status=?, note=? WHERE id=?";
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            if (room.getBuildingId() != null && room.getBuildingId() > 0) {
                ps.setInt(1, room.getBuildingId());
            } else {
                ps.setNull(1, Types.INTEGER);
            }
            ps.setString(2, room.getRoomNumber());
            ps.setString(3, room.getRoomType() != null ? room.getRoomType() : "STUDIO");
            ps.setInt(4, room.getFloor());
            ps.setDouble(5, room.getAreaSqm());
            ps.setLong(6, room.getBasePrice());
            ps.setInt(7, room.getMaxOccupants());
            ps.setString(8, room.getStatus().name());
            ps.setString(9, room.getNote() == null ? "" : room.getNote());
            ps.setInt(10, room.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM rooms WHERE id = ?";
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id); return ps.executeUpdate() > 0;
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public boolean hasActiveContract(int roomId) {
        String sql = "SELECT COUNT(*) FROM contracts WHERE room_id=? AND status='ACTIVE'";
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, roomId);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() && rs.getInt(1) > 0; }
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public void updateStatus(int roomId, String status, Connection conn) throws SQLException {
        String sql = "UPDATE rooms SET status=? WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status); ps.setInt(2, roomId); ps.executeUpdate();
        }
    }

    public boolean existsByRoomNumber(String roomNumber, int excludeId) {
        String sql = "SELECT COUNT(*) FROM rooms WHERE room_number=? AND id<>?";
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, roomNumber); ps.setInt(2, excludeId);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() && rs.getInt(1) > 0; }
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public Room findByRoomNumber(String roomNumber) {
        if (roomNumber == null || roomNumber.trim().isEmpty()) return null;
        String sql = """
            SELECT r.*, b.name AS building_name
            FROM rooms r
            LEFT JOIN buildings b ON r.building_id = b.id
            WHERE LOWER(r.room_number) = LOWER(?)
        """;
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, roomNumber.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
    }
}
