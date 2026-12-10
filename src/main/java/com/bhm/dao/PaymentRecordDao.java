package com.bhm.dao;

import com.bhm.config.DatabaseManager;
import com.bhm.model.PaymentRecord;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PaymentRecordDao {
    private final DatabaseManager db = DatabaseManager.getInstance();

    public void insert(int invoiceId, long amount, String date, String note, String source,
                       Connection conn) throws SQLException {
        String sql = "INSERT INTO payment_records(invoice_id,amount,payment_date,note,source) VALUES(?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, invoiceId);
            ps.setLong(2, amount);
            ps.setString(3, date);
            ps.setString(4, note == null ? "" : note);
            ps.setString(5, source);
            ps.executeUpdate();
        }
    }

    public long sumByInvoice(int invoiceId, Connection conn) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT COALESCE(SUM(amount),0) FROM payment_records WHERE invoice_id=?")) {
            ps.setInt(1, invoiceId);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? rs.getLong(1) : 0L; }
        }
    }

    public List<PaymentRecord> findByInvoice(int invoiceId) {
        List<PaymentRecord> result = new ArrayList<>();
        String sql = "SELECT * FROM payment_records WHERE invoice_id=? ORDER BY id";
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, invoiceId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) result.add(new PaymentRecord(rs.getInt("id"), rs.getInt("invoice_id"),
                    rs.getLong("amount"), rs.getString("payment_date"), rs.getString("note"),
                    rs.getString("source"), rs.getString("created_at")));
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return result;
    }
}
