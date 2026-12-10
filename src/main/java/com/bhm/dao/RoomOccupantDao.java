package com.bhm.dao;

import com.bhm.config.DatabaseManager;
import com.bhm.model.RoomOccupant;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RoomOccupantDao {
    private final DatabaseManager db = DatabaseManager.getInstance();

    private RoomOccupant map(ResultSet rs) throws SQLException {
        RoomOccupant o = new RoomOccupant(
            rs.getInt("id"),
            rs.getInt("contract_id"),
            rs.getString("full_name"),
            rs.getString("cccd"),
            rs.getString("phone"),
            rs.getString("relationship"),
            rs.getString("license_plate")
        );
        o.setCreatedAt(rs.getString("created_at"));
        return o;
    }

    public List<RoomOccupant> findByContractId(int contractId) {
        List<RoomOccupant> list = new ArrayList<>();
        String sql = "SELECT * FROM room_occupants WHERE contract_id = ? ORDER BY id";
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, contractId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return list;
    }

    public RoomOccupant findById(int id) {
        String sql = "SELECT * FROM room_occupants WHERE id = ?";
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public int insert(RoomOccupant o) {
        String sql = "INSERT INTO room_occupants(contract_id, full_name, cccd, phone, relationship, license_plate) VALUES(?,?,?,?,?,?)";
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, o.getContractId());
            ps.setString(2, o.getFullName());
            ps.setString(3, o.getCccd() != null ? o.getCccd() : "");
            ps.setString(4, o.getPhone() != null ? o.getPhone() : "");
            ps.setString(5, o.getRelationship() != null ? o.getRelationship() : "");
            ps.setString(6, o.getLicensePlate() != null ? o.getLicensePlate() : "");
            ps.executeUpdate();
            try (ResultSet gk = ps.getGeneratedKeys()) {
                return gk.next() ? gk.getInt(1) : -1;
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public boolean update(RoomOccupant o) {
        String sql = "UPDATE room_occupants SET full_name=?, cccd=?, phone=?, relationship=?, license_plate=? WHERE id=?";
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, o.getFullName());
            ps.setString(2, o.getCccd() != null ? o.getCccd() : "");
            ps.setString(3, o.getPhone() != null ? o.getPhone() : "");
            ps.setString(4, o.getRelationship() != null ? o.getRelationship() : "");
            ps.setString(5, o.getLicensePlate() != null ? o.getLicensePlate() : "");
            ps.setInt(6, o.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM room_occupants WHERE id = ?";
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public boolean deleteByContractId(int contractId) {
        String sql = "DELETE FROM room_occupants WHERE contract_id = ?";
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, contractId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { throw new RuntimeException(e); }
    }
}
