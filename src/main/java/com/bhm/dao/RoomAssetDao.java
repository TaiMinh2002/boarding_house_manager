package com.bhm.dao;

import com.bhm.config.DatabaseManager;
import com.bhm.model.RoomAsset;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RoomAssetDao {
    private final DatabaseManager db = DatabaseManager.getInstance();

    private RoomAsset map(ResultSet rs) throws SQLException {
        RoomAsset a = new RoomAsset(
            rs.getInt("id"),
            rs.getInt("room_id"),
            rs.getString("asset_name"),
            rs.getInt("quantity"),
            RoomAsset.Condition.fromLabel(rs.getString("condition")),
            rs.getString("note")
        );
        a.setCreatedAt(rs.getString("created_at"));
        return a;
    }

    public List<RoomAsset> findByRoomId(int roomId) {
        List<RoomAsset> list = new ArrayList<>();
        String sql = "SELECT * FROM room_assets WHERE room_id = ? ORDER BY asset_name";
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, roomId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return list;
    }

    public RoomAsset findById(int id) {
        String sql = "SELECT * FROM room_assets WHERE id = ?";
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public int insert(RoomAsset a) {
        String sql = "INSERT INTO room_assets(room_id, asset_name, quantity, condition, note) VALUES(?,?,?,?,?)";
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, a.getRoomId());
            ps.setString(2, a.getAssetName());
            ps.setInt(3, a.getQuantity());
            ps.setString(4, a.getCondition() != null ? a.getCondition().name() : RoomAsset.Condition.TOT.name());
            ps.setString(5, a.getNote() != null ? a.getNote() : "");
            ps.executeUpdate();
            try (ResultSet gk = ps.getGeneratedKeys()) {
                return gk.next() ? gk.getInt(1) : -1;
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public boolean update(RoomAsset a) {
        String sql = "UPDATE room_assets SET asset_name=?, quantity=?, condition=?, note=? WHERE id=?";
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, a.getAssetName());
            ps.setInt(2, a.getQuantity());
            ps.setString(3, a.getCondition() != null ? a.getCondition().name() : RoomAsset.Condition.TOT.name());
            ps.setString(4, a.getNote() != null ? a.getNote() : "");
            ps.setInt(5, a.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM room_assets WHERE id = ?";
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { throw new RuntimeException(e); }
    }
}
