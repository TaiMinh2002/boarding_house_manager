package com.bhm.dao;

import com.bhm.config.DatabaseManager;
import com.bhm.model.*;

import java.sql.*;
import java.util.*;

public class ContractDao {
    private final DatabaseManager db = DatabaseManager.getInstance();

    private Contract mapContract(ResultSet rs) throws SQLException {
        Contract c = new Contract();
        c.setId(rs.getInt("id")); c.setRoomId(rs.getInt("room_id"));
        c.setTenantId(rs.getInt("tenant_id")); c.setStartDate(rs.getString("start_date"));
        c.setEndDate(rs.getString("end_date")); c.setAgreedPrice(rs.getLong("agreed_price"));
        c.setDepositAmount(rs.getLong("deposit_amount")); c.setNumOccupants(rs.getInt("num_occupants"));
        c.setStatus(Contract.Status.valueOf(rs.getString("status"))); c.setNote(rs.getString("note"));
        return c;
    }

    private ContractViewDTO mapDTO(ResultSet rs) throws SQLException {
        ContractViewDTO dto = new ContractViewDTO();
        dto.setContractId(rs.getInt("id")); dto.setRoomNumber(rs.getString("room_number"));
        dto.setTenantName(rs.getString("full_name")); dto.setStartDate(rs.getString("start_date"));
        dto.setEndDate(rs.getString("end_date")); dto.setAgreedPrice(rs.getLong("agreed_price"));
        dto.setDepositAmount(rs.getLong("deposit_amount")); dto.setNumOccupants(rs.getInt("num_occupants"));
        dto.setStatus(rs.getString("status")); dto.setNote(rs.getString("note"));
        return dto;
    }

    public List<ContractViewDTO> findAllViewDTOs() {
        List<ContractViewDTO> list = new ArrayList<>();
        String sql = """
            SELECT co.*, r.room_number, t.full_name
            FROM contracts co
            JOIN rooms r ON r.id=co.room_id
            JOIN tenants t ON t.id=co.tenant_id
            ORDER BY co.status, co.end_date
            """;
        try (Connection c = db.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapDTO(rs));
        } catch (SQLException e) { throw new RuntimeException(e); }
        return list;
    }

    public Contract findById(int id) {
        String sql = "SELECT * FROM contracts WHERE id=?";
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? mapContract(rs) : null; }
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public List<Contract> findActiveByRoomId(int roomId) {
        List<Contract> list = new ArrayList<>();
        String sql = "SELECT * FROM contracts WHERE room_id=? AND status='ACTIVE'";
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, roomId);
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) list.add(mapContract(rs)); }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return list;
    }

    public int insert(Contract contract, Connection conn) throws SQLException {
        String sql = "INSERT INTO contracts(room_id,tenant_id,start_date,end_date,agreed_price,deposit_amount,num_occupants,status,note) VALUES(?,?,?,?,?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, contract.getRoomId()); ps.setInt(2, contract.getTenantId());
            ps.setString(3, contract.getStartDate()); ps.setString(4, contract.getEndDate());
            ps.setLong(5, contract.getAgreedPrice()); ps.setLong(6, contract.getDepositAmount());
            ps.setInt(7, contract.getNumOccupants()); ps.setString(8, "ACTIVE");
            ps.setString(9, contract.getNote() == null ? "" : contract.getNote());
            ps.executeUpdate();
            try (ResultSet gk = ps.getGeneratedKeys()) { return gk.next() ? gk.getInt(1) : -1; }
        }
    }

    public boolean update(Contract contract) {
        String sql = "UPDATE contracts SET end_date=?,agreed_price=?,num_occupants=?,note=? WHERE id=?";
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, contract.getEndDate()); ps.setLong(2, contract.getAgreedPrice());
            ps.setInt(3, contract.getNumOccupants()); ps.setString(4, contract.getNote());
            ps.setInt(5, contract.getId()); return ps.executeUpdate() > 0;
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public boolean updateStatus(int id, String status, Connection conn) throws SQLException {
        String sql = "UPDATE contracts SET status=? WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status); ps.setInt(2, id); return ps.executeUpdate() > 0;
        }
    }

    public List<ContractViewDTO> findExpiringSoon(int days) {
        List<ContractViewDTO> list = new ArrayList<>();
        String sql = """
            SELECT co.*, r.room_number, t.full_name
            FROM contracts co
            JOIN rooms r ON r.id=co.room_id
            JOIN tenants t ON t.id=co.tenant_id
            WHERE co.status='ACTIVE' AND co.end_date BETWEEN date('now') AND date('now','+'||?||' days')
            ORDER BY co.end_date
            """;
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, days);
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) list.add(mapDTO(rs)); }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return list;
    }

    public List<ContractViewDTO> findActiveViewDTOs() {
        List<ContractViewDTO> list = new ArrayList<>();
        String sql = """
            SELECT co.*, r.room_number, t.full_name
            FROM contracts co
            JOIN rooms r ON r.id=co.room_id
            JOIN tenants t ON t.id=co.tenant_id
            WHERE co.status='ACTIVE'
            ORDER BY r.room_number
            """;
        try (Connection c = db.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapDTO(rs));
        } catch (SQLException e) { throw new RuntimeException(e); }
        return list;
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM contracts WHERE id = ?";
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public boolean hasInvoices(int contractId) {
        String sql = "SELECT COUNT(*) FROM invoices WHERE contract_id = ?";
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, contractId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
    }
}
