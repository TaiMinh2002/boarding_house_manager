package com.bhm.dao;

import com.bhm.config.DatabaseManager;
import com.bhm.model.Setting;

import java.sql.*;
import java.util.*;

public class SettingDao {
    private final DatabaseManager db = DatabaseManager.getInstance();

    public Map<String, String> findAllAsMap() {
        Map<String, String> map = new LinkedHashMap<>();
        String sql = "SELECT key, value FROM settings ORDER BY key";
        try (Connection c = db.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) map.put(rs.getString("key"), rs.getString("value"));
        } catch (SQLException e) { throw new RuntimeException(e); }
        return map;
    }

    public String findValue(String key) {
        String sql = "SELECT value FROM settings WHERE key = ?";
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, key);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString("value") : null;
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public void upsert(String key, String value) {
        String sql = "INSERT INTO settings(key,value) VALUES(?,?) ON CONFLICT(key) DO UPDATE SET value=excluded.value";
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, key); ps.setString(2, value);
            ps.executeUpdate();
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public List<Setting> findAll() {
        List<Setting> list = new ArrayList<>();
        String sql = "SELECT key, value, description FROM settings ORDER BY key";
        try (Connection c = db.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(new Setting(rs.getString("key"), rs.getString("value"), rs.getString("description")));
        } catch (SQLException e) { throw new RuntimeException(e); }
        return list;
    }
}
