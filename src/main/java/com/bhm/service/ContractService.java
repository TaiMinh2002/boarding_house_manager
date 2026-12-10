package com.bhm.service;

import com.bhm.config.DatabaseManager;
import com.bhm.dao.*;
import com.bhm.model.*;
import com.bhm.util.DateUtils;
import com.bhm.util.ValidationUtils;

import java.sql.Connection;
import java.time.LocalDate;
import java.util.*;

public class ContractService {
    private final ContractDao contractDao = new ContractDao();
    private final RoomDao roomDao = new RoomDao();
    private final TenantDao tenantDao = new TenantDao();
    private final InvoiceDao invoiceDao = new InvoiceDao();
    private final PaymentRecordDao paymentDao = new PaymentRecordDao();
    private final SettlementDao settlementDao = new SettlementDao();
    private final DatabaseManager db = DatabaseManager.getInstance();

    public List<ContractViewDTO> getAllContracts() { return contractDao.findAllViewDTOs(); }

    public List<ContractViewDTO> getActiveContracts() { return contractDao.findActiveViewDTOs(); }

    public List<ContractViewDTO> getExpiringSoon(int days) { return contractDao.findExpiringSoon(days); }

    public Contract getContractById(int id) { return contractDao.findById(id); }

    public void createContract(Contract contract) throws Exception {
        validateContract(contract);

        Room room = roomDao.findById(contract.getRoomId());
        if (room == null) throw new IllegalArgumentException("Phòng không tồn tại.");
        if (room.getStatus() != Room.Status.AVAILABLE) {
            throw new IllegalStateException("Phòng " + room.getRoomNumber() + " không ở trạng thái Trống.");
        }

        try (Connection conn = db.getConnection()) {
            conn.setAutoCommit(false);
            try {
                contractDao.insert(contract, conn);
                roomDao.updateStatus(contract.getRoomId(), "OCCUPIED", conn);
                conn.commit();
            } catch (Exception e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public void renewContract(int id, String newEndDate, long newPrice) throws Exception {
        Contract c = contractDao.findById(id);
        if (c == null) throw new IllegalArgumentException("Không tìm thấy hợp đồng.");
        if (c.getStatus() != Contract.Status.ACTIVE) {
            throw new IllegalStateException("Chỉ có thể gia hạn hợp đồng đang có hiệu lực.");
        }

        ValidationUtils.requireDateNotEmpty(newEndDate, "Ngày kết thúc mới");
        ValidationUtils.requirePositive(newPrice, "Giá thuê mới");

        LocalDate curEnd = DateUtils.toLocalDate(c.getEndDate());
        LocalDate nextEnd = DateUtils.toLocalDate(newEndDate);
        if (curEnd != null && nextEnd != null && !nextEnd.isAfter(curEnd)) {
            throw new IllegalArgumentException("Ngày kết thúc mới phải sau ngày kết thúc hiện tại (" + DateUtils.formatDisplay(c.getEndDate()) + ").");
        }

        c.setEndDate(newEndDate);
        c.setAgreedPrice(newPrice);
        contractDao.update(c);
    }

    public TerminationSettlementDTO getTerminationSettlement(int contractId) {
        Contract c = contractDao.findById(contractId);
        if (c == null) throw new IllegalArgumentException("Không tìm thấy hợp đồng ID: " + contractId);

        Room r = roomDao.findById(c.getRoomId());
        Tenant t = tenantDao.findById(c.getTenantId());
        TerminationSettlementDTO saved = settlementDao.find(contractId);
        long unpaidDebt = saved == null ? invoiceDao.getTotalDebtByContract(contractId) : saved.getUnpaidDebt();

        TerminationSettlementDTO dto = new TerminationSettlementDTO();
        dto.setContractId(contractId);
        dto.setRoomId(c.getRoomId());
        dto.setRoomNumber(r != null ? r.getRoomNumber() : "");
        dto.setTenantName(t != null ? t.getFullName() : "");
        dto.setStartDate(c.getStartDate());
        dto.setEndDate(c.getEndDate());
        dto.setAgreedPrice(c.getAgreedPrice());
        dto.setDepositAmount(c.getDepositAmount());
        dto.setUnpaidDebt(unpaidDebt);
        dto.setNetRefund(c.getDepositAmount() - unpaidDebt);
        if (saved != null) {
            dto.setCompleted(true);
            dto.setTerminationDate(saved.getTerminationDate());
            dto.setNote(saved.getNote());
        }
        return dto;
    }

    public void terminateContract(int id) throws Exception {
        terminateContract(id, "");
    }

    public void terminateContract(int id, String note) throws Exception {
        Contract c = contractDao.findById(id);
        if (c == null) throw new IllegalArgumentException("Không tìm thấy hợp đồng.");
        if (c.getStatus() == Contract.Status.TERMINATED) {
            throw new IllegalStateException("Hợp đồng này đã được thanh lý trước đó.");
        }

        try (Connection conn = db.getConnection()) {
            conn.setAutoCommit(false);
            try {
                java.util.List<long[]> debts = invoiceDao.findDebtsByContract(id, conn);
                long debt = 0;
                for (long[] item : debts) debt = Math.addExact(debt, item[1]);
                long offset = Math.min(c.getDepositAmount(), debt);
                long remainingOffset = offset;
                for (long[] item : debts) {
                    if (remainingOffset == 0) break;
                    long applied = Math.min(remainingOffset, item[1]);
                    long[] amounts = invoiceDao.getAmounts((int) item[0], conn);
                    paymentDao.insert((int) item[0], applied, DateUtils.today(),
                            "Cấn cọc khi thanh lý hợp đồng #" + id, "DEPOSIT_OFFSET", conn);
                    long paid = paymentDao.sumByInvoice((int) item[0], conn);
                    invoiceDao.updatePayment((int) item[0], paid,
                            paid == amounts[0] ? "PAID" : "PARTIAL", DateUtils.today(), conn);
                    remainingOffset -= applied;
                }
                settlementDao.insert(id, c.getDepositAmount(), debt, offset,
                        c.getDepositAmount() - offset, debt - offset, DateUtils.today(), note, conn);
                contractDao.updateStatus(id, "TERMINATED", conn);
                roomDao.updateStatus(c.getRoomId(), "AVAILABLE", conn);
                conn.commit();
            } catch (Exception e) {
                conn.rollback();
                throw e;
            }
        }
    }

    private void validateContract(Contract c) {
        if (c.getRoomId() <= 0) throw new IllegalArgumentException("Vui lòng chọn phòng.");
        if (c.getTenantId() <= 0) throw new IllegalArgumentException("Vui lòng chọn khách thuê.");
        ValidationUtils.requireDateNotEmpty(c.getStartDate(), "Ngày bắt đầu");
        ValidationUtils.requireDateNotEmpty(c.getEndDate(), "Ngày kết thúc");

        LocalDate start = DateUtils.toLocalDate(c.getStartDate());
        LocalDate end = DateUtils.toLocalDate(c.getEndDate());
        if (start != null && end != null && !end.isAfter(start)) {
            throw new IllegalArgumentException("Ngày kết thúc phải sau ngày bắt đầu.");
        }

        ValidationUtils.requirePositive(c.getAgreedPrice(), "Giá thuê theo thỏa thuận");
        ValidationUtils.requireNonNegative(c.getDepositAmount(), "Tiền đặt cọc");
        ValidationUtils.requirePositiveInt(c.getNumOccupants(), "Số người ở");
    }

    public void deleteContract(int id) throws Exception {
        Contract c = contractDao.findById(id);
        if (c == null) throw new IllegalArgumentException("Không tìm thấy hợp đồng ID: " + id);
        if (contractDao.hasInvoices(id)) {
            throw new Exception("Không thể xóa hợp đồng này vì đã có hóa đơn phát sinh! Vui lòng thanh lý hợp đồng thay vì xóa.");
        }

        try (Connection conn = db.getConnection()) {
            conn.setAutoCommit(false);
            try {
                new RoomOccupantDao().deleteByContractId(id);
                contractDao.delete(id);
                List<Contract> active = contractDao.findActiveByRoomId(c.getRoomId());
                if (active.isEmpty()) {
                    roomDao.updateStatus(c.getRoomId(), "AVAILABLE", conn);
                }
                conn.commit();
            } catch (Exception e) {
                conn.rollback();
                throw e;
            }
        }
    }
}
