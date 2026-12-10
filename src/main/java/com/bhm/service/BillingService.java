package com.bhm.service;

import com.bhm.config.DatabaseManager;
import com.bhm.dao.*;
import com.bhm.model.*;
import com.bhm.util.DateUtils;

import java.sql.Connection;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.*;

public class BillingService {
    private final InvoiceDao invoiceDao = new InvoiceDao();
    private final UtilityReadingDao readingDao = new UtilityReadingDao();
    private final ContractDao contractDao = new ContractDao();
    private final SettingDao settingDao = new SettingDao();
    private final PaymentRecordDao paymentDao = new PaymentRecordDao();
    private final DatabaseManager db = DatabaseManager.getInstance();

    public List<InvoiceDetailDTO> getInvoicesByMonth(String billingMonth) {
        return invoiceDao.findDetailDTOsByMonth(billingMonth);
    }

    public List<InvoiceDetailDTO> getUnpaidInvoices() {
        return invoiceDao.findUnpaidDTOs();
    }

    public List<UtilityReadingViewDTO> getReadingViewsByMonth(String billingMonth) {
        return readingDao.findReadingViewsByMonth(billingMonth);
    }

    public List<Room> getUnrecordedRooms(String billingMonth) {
        return readingDao.findUnrecordedOccupiedRooms(billingMonth);
    }

    public UtilityReading getPreviousReading(int roomId, String billingMonth) {
        return readingDao.findLastReading(roomId, billingMonth);
    }

    public void saveReading(UtilityReading reading) {
        validateMonth(reading.getBillingMonth());
        if (reading.getNewElectric() < reading.getOldElectric()) {
            throw new IllegalArgumentException("Chỉ số điện mới (" + reading.getNewElectric()
                + ") phải >= chỉ số cũ (" + reading.getOldElectric() + ").");
        }
        if (reading.getNewWater() < reading.getOldWater()) {
            throw new IllegalArgumentException("Chỉ số nước mới (" + reading.getNewWater()
                + ") phải >= chỉ số cũ (" + reading.getOldWater() + ").");
        }
        if (reading.getRecordedDate() == null || reading.getRecordedDate().isBlank()) {
            reading.setRecordedDate(DateUtils.today());
        }
        readingDao.insertOrUpdate(reading);
    }

    public int generateInvoices(String billingMonth) throws Exception {
        YearMonth month = validateMonth(billingMonth);
        Map<String, String> settings = settingDao.findAllAsMap();
        long electricUnitPrice = Long.parseLong(settings.getOrDefault("electric_unit_price", "3800"));
        long waterUnitPrice    = Long.parseLong(settings.getOrDefault("water_unit_price", "25000"));
        String waterMode       = settings.getOrDefault("water_calc_mode", "BY_METER");
        long wifiFee           = Long.parseLong(settings.getOrDefault("wifi_fee", "100000"));
        long trashFee          = Long.parseLong(settings.getOrDefault("trash_fee", "30000"));
        long parkingFee        = Long.parseLong(settings.getOrDefault("parking_fee", "100000"));

        List<ContractViewDTO> activeContracts = contractDao.findActiveViewDTOs();
        int count = 0;

        try (Connection conn = db.getConnection()) {
            conn.setAutoCommit(false);
            try {
                List<String> missing = new ArrayList<>();
                List<Contract> eligible = new ArrayList<>();
                for (ContractViewDTO dto : activeContracts) {
                    Contract contract = contractDao.findById(dto.getContractId());
                    if (contract == null || !overlaps(contract, month)
                            || invoiceDao.existsByContractAndMonth(dto.getContractId(), billingMonth, conn)) {
                        continue;
                    }
                    eligible.add(contract);
                    if (readingDao.findByRoomAndMonth(contract.getRoomId(), billingMonth) == null) {
                        missing.add(dto.getRoomNumber());
                    }
                }
                if (!missing.isEmpty()) {
                    throw new IllegalStateException("Thiếu chỉ số điện nước kỳ " + billingMonth
                            + " cho phòng: " + String.join(", ", missing));
                }
                for (Contract contract : eligible) {

                    UtilityReading ur = readingDao.findByRoomAndMonth(contract.getRoomId(), billingMonth);

                    long electricFee = Math.round((ur.getNewElectric() - ur.getOldElectric()) * electricUnitPrice);
                    long waterFee;
                    if ("BY_METER".equals(waterMode)) {
                        waterFee = Math.round((ur.getNewWater() - ur.getOldWater()) * waterUnitPrice);
                    } else {
                        waterFee = contract.getNumOccupants() * waterUnitPrice;
                    }

                    long serviceFee = wifiFee + (trashFee + parkingFee) * contract.getNumOccupants();
                    LocalDate first = max(LocalDate.parse(contract.getStartDate()), month.atDay(1));
                    LocalDate last = min(LocalDate.parse(contract.getEndDate()), month.atEndOfMonth());
                    long days = ChronoUnit.DAYS.between(first, last) + 1;
                    long roomFee = Math.round((double) contract.getAgreedPrice() * days / month.lengthOfMonth());
                    long totalAmount = roomFee + electricFee + waterFee + serviceFee;

                    Invoice inv = new Invoice();
                    inv.setContractId(contract.getId());
                    inv.setReadingId(ur.getId());
                    inv.setBillingMonth(billingMonth);
                    inv.setRoomFee(roomFee);
                    inv.setElectricFee(electricFee);
                    inv.setWaterFee(waterFee);
                    inv.setServiceFee(serviceFee);
                    inv.setExtraFee(0L);
                    inv.setTotalAmount(totalAmount);
                    inv.setPaidAmount(0L);
                    inv.setStatus(Invoice.Status.UNPAID);
                    inv.setNote("");

                    invoiceDao.insert(inv, conn);
                    count++;
                }
                conn.commit();
            } catch (Exception e) {
                conn.rollback();
                throw e;
            }
        }
        return count;
    }

    private YearMonth validateMonth(String value) {
        if (value == null || !value.matches("\\d{4}-(0[1-9]|1[0-2])")) {
            throw new IllegalArgumentException("Kỳ hóa đơn phải có dạng yyyy-MM.");
        }
        return YearMonth.parse(value);
    }

    private boolean overlaps(Contract contract, YearMonth month) {
        return !LocalDate.parse(contract.getStartDate()).isAfter(month.atEndOfMonth())
                && !LocalDate.parse(contract.getEndDate()).isBefore(month.atDay(1));
    }

    private LocalDate max(LocalDate a, LocalDate b) { return a.isAfter(b) ? a : b; }
    private LocalDate min(LocalDate a, LocalDate b) { return a.isBefore(b) ? a : b; }

    public void recordPayment(int invoiceId, long paidAmount) throws Exception {
        recordPayment(invoiceId, paidAmount, "");
    }

    public void recordPayment(int invoiceId, long paidAmount, String note) throws Exception {
        if (paidAmount <= 0) {
            throw new IllegalArgumentException("Số tiền ghi nhận phải lớn hơn 0.");
        }
        try (Connection conn = db.getConnection()) {
            conn.setAutoCommit(false);
            try {
                long[] amounts = invoiceDao.getAmounts(invoiceId, conn);
                if (amounts == null) throw new IllegalArgumentException("Không tìm thấy hóa đơn ID: " + invoiceId);
                if (paidAmount > amounts[0] - amounts[1]) {
                    throw new IllegalArgumentException("Số tiền ghi nhận vượt số còn nợ.");
                }
                paymentDao.insert(invoiceId, paidAmount, DateUtils.today(), note, "PAYMENT", conn);
                long newPaid = paymentDao.sumByInvoice(invoiceId, conn);
                invoiceDao.updatePayment(invoiceId, newPaid,
                        newPaid == amounts[0] ? "PAID" : "PARTIAL", DateUtils.today(), conn);
                conn.commit();
            } catch (Exception e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public List<PaymentRecord> getPaymentHistory(int invoiceId) {
        return paymentDao.findByInvoice(invoiceId);
    }

    public void updateExtraFee(int invoiceId, long extraFee) throws Exception {
        updateExtraFee(invoiceId, extraFee, "");
    }

    public void updateExtraFee(int invoiceId, long extraFee, String note) throws Exception {
        Invoice inv = invoiceDao.findById(invoiceId);
        if (inv == null) throw new IllegalArgumentException("Không tìm thấy hóa đơn ID: " + invoiceId);
        long total = inv.getRoomFee() + inv.getElectricFee() + inv.getWaterFee()
                + inv.getServiceFee() + extraFee;
        if (total < inv.getPaidAmount() || total < 0) {
            throw new IllegalArgumentException("Tổng hóa đơn không được thấp hơn số đã ghi nhận hoặc âm.");
        }
        if (extraFee == inv.getExtraFee()) return;
        String status = inv.getPaidAmount() == total ? "PAID"
                : inv.getPaidAmount() > 0 ? "PARTIAL" : "UNPAID";
        try (Connection conn = db.getConnection()) {
            conn.setAutoCommit(false);
            try {
                invoiceDao.updateExtraFee(invoiceId, extraFee, total, status,
                        inv.getExtraFee(), inv.getTotalAmount(), inv.getPaidAmount(), note, conn);
                conn.commit();
            } catch (Exception e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public Invoice getInvoiceById(int id) {
        return invoiceDao.findById(id);
    }

    public void deleteReading(int id) throws Exception {
        if (readingDao.isReadingUsedInInvoice(id)) {
            throw new Exception("Không thể xóa chỉ số này vì đã được dùng để lập hóa đơn! Vui lòng xóa hóa đơn tương ứng trước.");
        }
        boolean ok = readingDao.delete(id);
        if (!ok) throw new IllegalArgumentException("Không tìm thấy bản ghi chỉ số ID: " + id);
    }

    public void deleteInvoice(int id) throws Exception {
        Invoice inv = invoiceDao.findById(id);
        if (inv == null) throw new IllegalArgumentException("Không tìm thấy hóa đơn ID: " + id);
        if (!paymentDao.findByInvoice(id).isEmpty()) {
            throw new IllegalStateException("Hóa đơn đã có lịch sử ghi nhận thu tiền hoặc cấn cọc, không thể xóa.");
        }
        if (!invoiceDao.delete(id)) {
            throw new IllegalStateException("Hóa đơn đã có lịch sử ghi nhận hoặc điều chỉnh, không thể xóa.");
        }
    }
}
