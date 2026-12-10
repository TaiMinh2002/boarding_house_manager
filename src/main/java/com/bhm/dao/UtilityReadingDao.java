package com.bhm.dao;

import com.bhm.config.DatabaseManager;
import com.bhm.model.*;

import java.sql.*;
import java.util.*;

public class UtilityReadingDao {
    private final DatabaseManager db = DatabaseManager.getInstance();

    private UtilityReading map(ResultSet rs) throws SQLException {
        UtilityReading ur = new UtilityReading();
        ur.setId(rs.getInt("id")); ur.setRoomId(rs.getInt("room_id"));
        ur.setBillingMonth(rs.getString("billing_month"));
        ur.setOldElectric(rs.getDouble("old_electric")); ur.setNewElectric(rs.getDouble("new_electric"));
        ur.setOldWater(rs.getDouble("old_water")); ur.setNewWater(rs.getDouble("new_water"));
        ur.setRecordedDate(rs.getString("recorded_date"));
        return ur;
    }

    public List<UtilityReading> findByMonth(String billingMonth) {
        List<UtilityReading> list = new ArrayList<>();
        String sql = "SELECT * FROM utility_readings WHERE billing_month=? ORDER BY room_id";
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, billingMonth);
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) list.add(map(rs)); }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return list;
    }

    public UtilityReading findByRoomAndMonth(int roomId, String billingMonth) {
        String sql = "SELECT * FROM utility_readings WHERE room_id=? AND billing_month=?";
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, roomId); ps.setString(2, billingMonth);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? map(rs) : null; }
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    /** Lấy chỉ số mới nhất trước tháng beforeMonth làm giá trị old cho tháng mới */
    public UtilityReading findLastReading(int roomId, String beforeMonth) {
        String sql = "SELECT * FROM utility_readings WHERE room_id=? AND billing_month < ? ORDER BY billing_month DESC LIMIT 1";
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, roomId); ps.setString(2, beforeMonth);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? map(rs) : null; }
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public int insertOrUpdate(UtilityReading ur) {
        String sql = """
            INSERT INTO utility_readings(room_id,billing_month,old_electric,new_electric,old_water,new_water,recorded_date)
            VALUES(?,?,?,?,?,?,?)
            ON CONFLICT(room_id,billing_month) DO UPDATE SET
              old_electric=excluded.old_electric, new_electric=excluded.new_electric,
              old_water=excluded.old_water, new_water=excluded.new_water,
              recorded_date=excluded.recorded_date
            WHERE NOT EXISTS (SELECT 1 FROM invoices WHERE reading_id=utility_readings.id)
            """;
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, ur.getRoomId()); ps.setString(2, ur.getBillingMonth());
            ps.setDouble(3, ur.getOldElectric()); ps.setDouble(4, ur.getNewElectric());
            ps.setDouble(5, ur.getOldWater()); ps.setDouble(6, ur.getNewWater());
            ps.setString(7, ur.getRecordedDate() != null ? ur.getRecordedDate() : com.bhm.util.DateUtils.today());
            if (ps.executeUpdate() == 0) {
                throw new IllegalStateException("Chỉ số đã liên kết với hóa đơn. Xóa hóa đơn chưa thu trước khi sửa.");
            }
            try (ResultSet gk = ps.getGeneratedKeys()) { return gk.next() ? gk.getInt(1) : -1; }
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    /** Lấy phòng OCCUPIED chưa có chỉ số tháng billingMonth */
    public List<Room> findUnrecordedOccupiedRooms(String billingMonth) {
        List<Room> list = new ArrayList<>();
        String sql = """
            SELECT r.* FROM rooms r
            JOIN contracts co ON co.room_id=r.id AND co.status='ACTIVE'
            WHERE r.status='OCCUPIED'
              AND substr(co.start_date,1,7)<=? AND substr(co.end_date,1,7)>=?
              AND NOT EXISTS (SELECT 1 FROM utility_readings ur WHERE ur.room_id=r.id AND ur.billing_month=?)
            ORDER BY r.floor, r.room_number
            """;
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, billingMonth); ps.setString(2, billingMonth); ps.setString(3, billingMonth);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(new Room(rs.getInt("id"), rs.getString("room_number"),
                    rs.getInt("floor"), rs.getDouble("area_m2"), rs.getLong("base_price"),
                    rs.getInt("max_occupants"), Room.Status.valueOf(rs.getString("status")), rs.getString("note")));
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return list;
    }

    /** Lấy toàn bộ danh sách phòng đang thuê kèm trạng thái chốt chỉ số của tháng billingMonth */
    public List<UtilityReadingViewDTO> findReadingViewsByMonth(String billingMonth) {
        List<UtilityReadingViewDTO> result = new ArrayList<>();
        String sql = """
            SELECT co.id AS contract_id, co.room_id, co.num_occupants,
                   r.room_number, t.full_name AS tenant_name,
                   ur.id AS reading_id, ur.old_electric, ur.new_electric,
                   ur.old_water, ur.new_water, ur.recorded_date
            FROM contracts co
            JOIN rooms r ON r.id = co.room_id
            JOIN tenants t ON t.id = co.tenant_id
            LEFT JOIN utility_readings ur ON ur.room_id = co.room_id AND ur.billing_month = ?
            WHERE co.status = 'ACTIVE'
              AND substr(co.start_date,1,7)<=? AND substr(co.end_date,1,7)>=?
            ORDER BY r.floor, r.room_number
            """;
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, billingMonth); ps.setString(2, billingMonth); ps.setString(3, billingMonth);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    UtilityReadingViewDTO dto = new UtilityReadingViewDTO();
                    int roomId = rs.getInt("room_id");
                    dto.setRoomId(roomId);
                    dto.setContractId(rs.getInt("contract_id"));
                    dto.setNumOccupants(rs.getInt("num_occupants"));
                    dto.setRoomNumber(rs.getString("room_number"));
                    dto.setTenantName(rs.getString("tenant_name"));
                    dto.setBillingMonth(billingMonth);

                    int readingId = rs.getInt("reading_id");
                    if (!rs.wasNull() && readingId > 0) {
                        dto.setReadingId(readingId);
                        dto.setOldElectric(rs.getDouble("old_electric"));
                        dto.setNewElectric(rs.getDouble("new_electric"));
                        dto.setOldWater(rs.getDouble("old_water"));
                        dto.setNewWater(rs.getDouble("new_water"));
                        dto.setRecordedDate(rs.getString("recorded_date"));
                        dto.setRecorded(true);
                    } else {
                        // Tự tìm số cũ từ tháng gần nhất trước đó
                        UtilityReading last = findLastReading(roomId, billingMonth);
                        double prevElec = last != null ? last.getNewElectric() : 0.0;
                        double prevWater = last != null ? last.getNewWater() : 0.0;
                        dto.setOldElectric(prevElec);
                        dto.setNewElectric(prevElec);
                        dto.setOldWater(prevWater);
                        dto.setNewWater(prevWater);
                        dto.setRecordedDate(com.bhm.util.DateUtils.today());
                        dto.setRecorded(false);
                    }
                    result.add(dto);
                }
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return result;
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM utility_readings WHERE id = ?";
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public boolean isReadingUsedInInvoice(int readingId) {
        String sql = "SELECT COUNT(*) FROM invoices WHERE reading_id = ?";
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, readingId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
    }
}
