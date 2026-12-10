package com.bhm.dao;

import com.bhm.config.DatabaseManager;
import com.bhm.model.Building;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BuildingDao {
    private final DatabaseManager db = DatabaseManager.getInstance();

    private Building map(ResultSet rs) throws SQLException {
        Building b = new Building(
            rs.getInt("id"),
            rs.getString("name"),
            rs.getString("address"),
            rs.getInt("floors"),
            rs.getString("description")
        );
        b.setCreatedAt(rs.getString("created_at"));
        try {
            b.setRoomCount(rs.getInt("room_count"));
        } catch (SQLException ignored) {}
        return b;
    }

    public List<Building> findAll() {
        List<Building> list = new ArrayList<>();
        String sql = """
            SELECT b.*, COUNT(r.id) AS room_count
            FROM buildings b
            LEFT JOIN rooms r ON b.id = r.building_id
            GROUP BY b.id
            ORDER BY b.name
        """;
        try (Connection c = db.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) { throw new RuntimeException(e); }
        return list;
    }

    public Building findById(int id) {
        String sql = """
            SELECT b.*, COUNT(r.id) AS room_count
            FROM buildings b
            LEFT JOIN rooms r ON b.id = r.building_id
            WHERE b.id = ?
            GROUP BY b.id
        """;
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public int insert(Building b) {
        String sql = "INSERT INTO buildings(name, address, floors, description) VALUES(?,?,?,?)";
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, b.getName());
            ps.setString(2, b.getAddress() != null ? b.getAddress() : "");
            ps.setInt(3, b.getFloors() > 0 ? b.getFloors() : 1);
            ps.setString(4, b.getDescription() != null ? b.getDescription() : "");
            ps.executeUpdate();
            try (ResultSet gk = ps.getGeneratedKeys()) {
                return gk.next() ? gk.getInt(1) : -1;
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public boolean update(Building b) {
        String sql = "UPDATE buildings SET name=?, address=?, floors=?, description=? WHERE id=?";
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, b.getName());
            ps.setString(2, b.getAddress() != null ? b.getAddress() : "");
            ps.setInt(3, b.getFloors() > 0 ? b.getFloors() : 1);
            ps.setString(4, b.getDescription() != null ? b.getDescription() : "");
            ps.setInt(5, b.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM buildings WHERE id = ?";
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public boolean existsByName(String name, int excludeId) {
        String sql = "SELECT COUNT(*) FROM buildings WHERE LOWER(name)=LOWER(?) AND id<>?";
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, name.trim());
            ps.setInt(2, excludeId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public Building findByName(String name) {
        String sql = """
            SELECT b.*, COUNT(r.id) AS room_count
            FROM buildings b
            LEFT JOIN rooms r ON b.id = r.building_id
            WHERE LOWER(b.name) = LOWER(?)
            GROUP BY b.id
        """;
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, name.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public int countRooms(int buildingId) {
        String sql = "SELECT COUNT(*) FROM rooms WHERE building_id = ?";
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, buildingId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
    }
}
