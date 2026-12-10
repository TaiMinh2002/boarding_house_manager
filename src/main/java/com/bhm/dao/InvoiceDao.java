package com.bhm.dao;

import com.bhm.config.DatabaseManager;
import com.bhm.model.*;

import java.sql.*;
import java.util.*;

public class InvoiceDao {
    private final DatabaseManager db = DatabaseManager.getInstance();

    private InvoiceDetailDTO mapDTO(ResultSet rs) throws SQLException {
        InvoiceDetailDTO d = new InvoiceDetailDTO();
        d.setInvoiceId(rs.getInt("id")); d.setContractId(rs.getInt("contract_id"));
        d.setRoomNumber(rs.getString("room_number")); d.setTenantName(rs.getString("full_name"));
        d.setBillingMonth(rs.getString("billing_month")); d.setRoomFee(rs.getLong("room_fee"));
        d.setElectricFee(rs.getLong("electric_fee")); d.setWaterFee(rs.getLong("water_fee"));
        d.setServiceFee(rs.getLong("service_fee")); d.setExtraFee(rs.getLong("extra_fee"));
        d.setTotalAmount(rs.getLong("total_amount")); d.setPaidAmount(rs.getLong("paid_amount"));
        d.setRemaining(rs.getLong("total_amount") - rs.getLong("paid_amount"));
        d.setStatus(rs.getString("status")); d.setPaidDate(rs.getString("paid_date"));
        d.setNote(rs.getString("note"));
        d.setOldElectric(rs.getDouble("old_electric")); d.setNewElectric(rs.getDouble("new_electric"));
        d.setOldWater(rs.getDouble("old_water")); d.setNewWater(rs.getDouble("new_water"));
        return d;
    }

    private static final String DTO_SQL = """
        SELECT inv.*, r.room_number, t.full_name,
               COALESCE(ur.old_electric,0) AS old_electric, COALESCE(ur.new_electric,0) AS new_electric,
               COALESCE(ur.old_water,0) AS old_water, COALESCE(ur.new_water,0) AS new_water
        FROM invoices inv
        JOIN contracts co ON co.id=inv.contract_id
        JOIN rooms r ON r.id=co.room_id
        JOIN tenants t ON t.id=co.tenant_id
        LEFT JOIN utility_readings ur ON ur.id=inv.reading_id
        """;

    public List<InvoiceDetailDTO> findDetailDTOsByMonth(String billingMonth) {
        List<InvoiceDetailDTO> list = new ArrayList<>();
        String sql = DTO_SQL + " WHERE inv.billing_month=? ORDER BY r.room_number";
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, billingMonth);
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) list.add(mapDTO(rs)); }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return list;
    }

    public List<InvoiceDetailDTO> findUnpaidDTOs() {
        List<InvoiceDetailDTO> list = new ArrayList<>();
        String sql = DTO_SQL + " WHERE inv.status IN ('UNPAID','PARTIAL') ORDER BY r.room_number";
        try (Connection c = db.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapDTO(rs));
        } catch (SQLException e) { throw new RuntimeException(e); }
        return list;
    }

    public Invoice findById(int id) {
        String sql = "SELECT * FROM invoices WHERE id=?";
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                Invoice inv = new Invoice();
                inv.setId(rs.getInt("id")); inv.setContractId(rs.getInt("contract_id"));
                int rid = rs.getInt("reading_id"); inv.setReadingId(rs.wasNull() ? null : rid);
                inv.setBillingMonth(rs.getString("billing_month"));
                inv.setRoomFee(rs.getLong("room_fee")); inv.setElectricFee(rs.getLong("electric_fee"));
                inv.setWaterFee(rs.getLong("water_fee")); inv.setServiceFee(rs.getLong("service_fee"));
                inv.setExtraFee(rs.getLong("extra_fee")); inv.setTotalAmount(rs.getLong("total_amount"));
                inv.setPaidAmount(rs.getLong("paid_amount")); inv.setStatus(Invoice.Status.valueOf(rs.getString("status")));
                inv.setPaidDate(rs.getString("paid_date")); inv.setNote(rs.getString("note"));
                return inv;
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public long[] getAmounts(int id, Connection conn) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT total_amount, paid_amount FROM invoices WHERE id=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? new long[]{rs.getLong(1), rs.getLong(2)} : null;
            }
        }
    }

    public boolean existsByContractAndMonth(int contractId, String month, Connection conn) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT 1 FROM invoices WHERE contract_id=? AND billing_month=?")) {
            ps.setInt(1, contractId); ps.setString(2, month);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        }
    }

    public void updatePayment(int id, long paid, String status, String date, Connection conn) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "UPDATE invoices SET paid_amount=?,status=?,paid_date=? WHERE id=?")) {
            ps.setLong(1, paid); ps.setString(2, status); ps.setString(3, date); ps.setInt(4, id);
            if (ps.executeUpdate() != 1) throw new SQLException("Không tìm thấy hóa đơn ID: " + id);
        }
    }

    public List<long[]> findDebtsByContract(int contractId, Connection conn) throws SQLException {
        List<long[]> debts = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT id, total_amount-paid_amount AS debt FROM invoices WHERE contract_id=? AND total_amount>paid_amount ORDER BY billing_month,id")) {
            ps.setInt(1, contractId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) debts.add(new long[]{rs.getInt("id"), rs.getLong("debt")});
            }
        }
        return debts;
    }

    public boolean existsByContractAndMonth(int contractId, String billingMonth) {
        String sql = "SELECT COUNT(*) FROM invoices WHERE contract_id=? AND billing_month=?";
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, contractId); ps.setString(2, billingMonth);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() && rs.getInt(1) > 0; }
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public int insert(Invoice inv, Connection conn) throws SQLException {
        String sql = "INSERT INTO invoices(contract_id,reading_id,billing_month,room_fee,electric_fee,water_fee,service_fee,extra_fee,total_amount,paid_amount,status,paid_date,note) VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, inv.getContractId());
            if (inv.getReadingId() != null) ps.setInt(2, inv.getReadingId()); else ps.setNull(2, Types.INTEGER);
            ps.setString(3, inv.getBillingMonth());
            ps.setLong(4, inv.getRoomFee()); ps.setLong(5, inv.getElectricFee());
            ps.setLong(6, inv.getWaterFee()); ps.setLong(7, inv.getServiceFee());
            ps.setLong(8, inv.getExtraFee()); ps.setLong(9, inv.getTotalAmount());
            ps.setLong(10, inv.getPaidAmount()); ps.setString(11, inv.getStatus().name());
            if (inv.getPaidDate() != null) ps.setString(12, inv.getPaidDate()); else ps.setNull(12, Types.VARCHAR);
            ps.setString(13, inv.getNote() == null ? "" : inv.getNote());
            ps.executeUpdate();
            try (ResultSet gk = ps.getGeneratedKeys()) { return gk.next() ? gk.getInt(1) : -1; }
        }
    }

    public void updateExtraFee(int id, long extraFee, long total, String status,
                               long oldExtra, long oldTotal, long oldPaid, String note,
                               Connection conn) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "UPDATE invoices SET extra_fee=?,total_amount=?,status=? WHERE id=? AND paid_amount<=? AND extra_fee=? AND total_amount=? AND paid_amount=?")) {
            ps.setLong(1, extraFee); ps.setLong(2, total); ps.setString(3, status);
            ps.setInt(4, id); ps.setLong(5, total);
            ps.setLong(6, oldExtra); ps.setLong(7, oldTotal);
            ps.setLong(8, oldPaid);
            if (ps.executeUpdate() != 1) throw new IllegalStateException("Hóa đơn đã thay đổi hoặc tổng mới thấp hơn số đã ghi nhận.");
        }
        try (PreparedStatement ps = conn.prepareStatement("""
                INSERT INTO invoice_adjustments(invoice_id,old_extra_fee,new_extra_fee,old_total,new_total,note)
                VALUES(?,?,?,?,?,?)
                """)) {
            ps.setInt(1, id); ps.setLong(2, oldExtra); ps.setLong(3, extraFee);
            ps.setLong(4, oldTotal); ps.setLong(5, total); ps.setString(6, note == null ? "" : note);
            ps.executeUpdate();
        }
    }

    public long getTotalDebtByContract(int contractId) {
        String sql = "SELECT COALESCE(SUM(total_amount - paid_amount), 0) FROM invoices WHERE contract_id=? AND status IN ('UNPAID','PARTIAL')";
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, contractId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getLong(1) : 0L;
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public long getMonthlyRevenue(String billingMonth) {
        String sql = """
            SELECT COALESCE(SUM(p.amount),0) FROM payment_records p
            JOIN invoices i ON i.id=p.invoice_id
            WHERE i.billing_month=? AND p.source IN ('PAYMENT','MIGRATION')
            """;
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, billingMonth);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? rs.getLong(1) : 0L; }
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public long getTotalDebt() {
        String sql = "SELECT COALESCE(SUM(total_amount - paid_amount),0) FROM invoices WHERE status IN ('UNPAID','PARTIAL')";
        try (Connection c = db.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            return rs.next() ? rs.getLong(1) : 0L;
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public long getYearlyMonthRevenue(int year, int month) {
        String billingMonth = String.format("%04d-%02d", year, month);
        return getMonthlyRevenue(billingMonth);
    }

    public static class MonthlyStat {
        public int month;
        public long revenue;      // Thực thu
        public long debt;         // Nợ chưa thu
        public long totalInvoiced;// Tổng tiền hóa đơn
        public int totalCount;
        public int paidCount;
    }

    public List<MonthlyStat> getMonthlyStatsForYear(int year) {
        List<MonthlyStat> stats = new ArrayList<>();
        for (int m = 1; m <= 12; m++) {
            String ym = String.format("%04d-%02d", year, m);
            String sql = """
                SELECT COALESCE(SUM((SELECT COALESCE(SUM(p.amount),0) FROM payment_records p
                    WHERE p.invoice_id=invoices.id AND p.source IN ('PAYMENT','MIGRATION'))), 0) AS rev,
                       COALESCE(SUM(total_amount - paid_amount), 0) AS debt,
                       COALESCE(SUM(total_amount), 0) AS total_inv,
                       COUNT(*) AS cnt,
                       COUNT(CASE WHEN status='PAID' THEN 1 END) AS paid_cnt
                FROM invoices
                WHERE billing_month = ?
                """;
            MonthlyStat stat = new MonthlyStat();
            stat.month = m;
            try (Connection c = db.getConnection();
                 PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setString(1, ym);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        stat.revenue = rs.getLong("rev");
                        stat.debt = rs.getLong("debt");
                        stat.totalInvoiced = rs.getLong("total_inv");
                        stat.totalCount = rs.getInt("cnt");
                        stat.paidCount = rs.getInt("paid_cnt");
                    }
                }
            } catch (SQLException e) { throw new RuntimeException(e); }
            stats.add(stat);
        }
        return stats;
    }

    public boolean delete(int id) {
        String sql = """
            DELETE FROM invoices WHERE id = ?
              AND NOT EXISTS (SELECT 1 FROM payment_records WHERE invoice_id=invoices.id)
              AND NOT EXISTS (SELECT 1 FROM invoice_adjustments WHERE invoice_id=invoices.id)
            """;
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { throw new RuntimeException(e); }
    }
}
