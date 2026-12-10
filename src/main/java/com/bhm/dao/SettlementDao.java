package com.bhm.dao;

import com.bhm.config.DatabaseManager;
import java.sql.*;

public class SettlementDao {
    private final DatabaseManager db = DatabaseManager.getInstance();

    public void insert(int contractId, long deposit, long debt, long offset, long refund,
                       long remaining, String date, String note, Connection conn) throws SQLException {
        String sql = """
            INSERT INTO termination_settlements(contract_id,deposit_amount,debt_at_termination,
                deposit_offset,refund_amount,remaining_debt,termination_date,note)
            VALUES(?,?,?,?,?,?,?,?)
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, contractId); ps.setLong(2, deposit); ps.setLong(3, debt);
            ps.setLong(4, offset); ps.setLong(5, refund); ps.setLong(6, remaining);
            ps.setString(7, date); ps.setString(8, note == null ? "" : note);
            ps.executeUpdate();
        }
    }

    public com.bhm.model.TerminationSettlementDTO find(int contractId) {
        String sql = "SELECT * FROM termination_settlements WHERE contract_id=?";
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, contractId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                com.bhm.model.TerminationSettlementDTO dto = new com.bhm.model.TerminationSettlementDTO();
                dto.setCompleted(true);
                dto.setDepositAmount(rs.getLong("deposit_amount"));
                dto.setUnpaidDebt(rs.getLong("debt_at_termination"));
                dto.setNetRefund(rs.getLong("refund_amount") - rs.getLong("remaining_debt"));
                dto.setTerminationDate(rs.getString("termination_date"));
                dto.setNote(rs.getString("note"));
                return dto;
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
    }
}
