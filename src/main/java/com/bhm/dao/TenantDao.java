package com.bhm.dao;

import com.bhm.config.DatabaseManager;
import com.bhm.model.Tenant;

import java.sql.*;
import java.util.*;

public class TenantDao {
    private final DatabaseManager db = DatabaseManager.getInstance();

    private Tenant map(ResultSet rs) throws SQLException {
        return new Tenant(rs.getInt("id"), rs.getString("full_name"), rs.getString("cccd"),
            rs.getString("phone"), rs.getString("birth_date"), rs.getString("hometown"),
            rs.getString("license_plate"), rs.getString("created_at"));
    }

    public List<Tenant> findAll() {
        List<Tenant> list = new ArrayList<>();
        String sql = "SELECT * FROM tenants ORDER BY full_name";
        try (Connection c = db.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) { throw new RuntimeException(e); }
        return list;
    }

    public Tenant findById(int id) {
        String sql = "SELECT * FROM tenants WHERE id = ?";
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? map(rs) : null; }
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public List<Tenant> search(String keyword) {
        List<Tenant> list = new ArrayList<>();
        String kw = "%" + keyword + "%";
        String sql = "SELECT * FROM tenants WHERE full_name LIKE ? OR phone LIKE ? OR cccd LIKE ? OR license_plate LIKE ? ORDER BY full_name";
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1,kw); ps.setString(2,kw); ps.setString(3,kw); ps.setString(4,kw);
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) list.add(map(rs)); }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return list;
    }

    public int insert(Tenant t) {
        String sql = "INSERT INTO tenants(full_name,cccd,phone,birth_date,hometown,license_plate,created_at) VALUES(?,?,?,?,?,?,?)";
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, t.getFullName()); ps.setString(2, t.getCccd());
            ps.setString(3, t.getPhone()); ps.setString(4, t.getBirthDate());
            ps.setString(5, t.getHometown()); ps.setString(6, t.getLicensePlate());
            ps.setString(7, t.getCreatedAt() != null ? t.getCreatedAt() : com.bhm.util.DateUtils.today());
            ps.executeUpdate();
            try (ResultSet gk = ps.getGeneratedKeys()) { return gk.next() ? gk.getInt(1) : -1; }
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public boolean update(Tenant t) {
        String sql = "UPDATE tenants SET full_name=?,cccd=?,phone=?,birth_date=?,hometown=?,license_plate=? WHERE id=?";
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, t.getFullName()); ps.setString(2, t.getCccd());
            ps.setString(3, t.getPhone()); ps.setString(4, t.getBirthDate());
            ps.setString(5, t.getHometown()); ps.setString(6, t.getLicensePlate());
            ps.setInt(7, t.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM tenants WHERE id = ?";
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id); return ps.executeUpdate() > 0;
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public boolean hasActiveContract(int tenantId) {
        String sql = "SELECT COUNT(*) FROM contracts WHERE tenant_id=? AND status='ACTIVE'";
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, tenantId);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() && rs.getInt(1) > 0; }
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public boolean existsByCccd(String cccd, int excludeId) {
        String sql = "SELECT COUNT(*) FROM tenants WHERE cccd=? AND id<>?";
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, cccd); ps.setInt(2, excludeId);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() && rs.getInt(1) > 0; }
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public Tenant findByCccd(String cccd) {
        if (cccd == null || cccd.trim().isEmpty()) return null;
        String sql = "SELECT * FROM tenants WHERE cccd = ?";
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, cccd.trim());
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? map(rs) : null; }
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public List<Object[]> findAllWithRoom() {
        List<Object[]> list = new ArrayList<>();
        String sql = """
            SELECT t.*, r.room_number
            FROM tenants t
            LEFT JOIN contracts co ON co.tenant_id=t.id AND co.status='ACTIVE'
            LEFT JOIN rooms r ON r.id=co.room_id
            ORDER BY t.full_name
            """;
        try (Connection c = db.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Tenant t = map(rs);
                String roomNum = rs.getString("room_number");
                list.add(new Object[]{t, roomNum != null ? roomNum : ""});
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return list;
    }
}
