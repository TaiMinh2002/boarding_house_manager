package com.bhm.service;

import com.bhm.config.DatabaseManager;
import com.bhm.dao.*;
import com.bhm.model.*;
import com.bhm.util.DateUtils;

import java.sql.Connection;
import java.util.*;

public class BillingService {
    private final InvoiceDao invoiceDao = new InvoiceDao();
    private final UtilityReadingDao readingDao = new UtilityReadingDao();
    private final ContractDao contractDao = new ContractDao();
    private final SettingDao settingDao = new SettingDao();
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
                for (ContractViewDTO dto : activeContracts) {
                    if (invoiceDao.existsByContractAndMonth(dto.getContractId(), billingMonth)) {
                        continue;
                    }
                    Contract contract = contractDao.findById(dto.getContractId());
                    if (contract == null) continue;

                    UtilityReading ur = readingDao.findByRoomAndMonth(contract.getRoomId(), billingMonth);

                    long electricFee = 0, waterFee = 0;
                    Integer readingId = null;
                    if (ur != null) {
                        readingId = ur.getId();
                        electricFee = Math.round((ur.getNewElectric() - ur.getOldElectric()) * electricUnitPrice);
                        if ("BY_METER".equals(waterMode)) {
                            waterFee = Math.round((ur.getNewWater() - ur.getOldWater()) * waterUnitPrice);
                        } else {
                            waterFee = contract.getNumOccupants() * waterUnitPrice;
                        }
                    } else {
                        // Nếu chưa chốt chỉ số, nếu tính theo người thì vẫn tính nước theo người
                        if ("BY_PERSON".equals(waterMode)) {
                            waterFee = contract.getNumOccupants() * waterUnitPrice;
                        }
                    }

                    long serviceFee = wifiFee + (trashFee + parkingFee) * contract.getNumOccupants();
                    long totalAmount = contract.getAgreedPrice() + electricFee + waterFee + serviceFee;

                    Invoice inv = new Invoice();
                    inv.setContractId(contract.getId());
                    inv.setReadingId(readingId);
                    inv.setBillingMonth(billingMonth);
                    inv.setRoomFee(contract.getAgreedPrice());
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

    public void recordPayment(int invoiceId, long paidAmount) throws Exception {
        if (paidAmount <= 0) {
            throw new IllegalArgumentException("Số tiền thanh toán phải lớn hơn 0.");
        }
        Invoice inv = invoiceDao.findById(invoiceId);
        if (inv == null) throw new IllegalArgumentException("Không tìm thấy hóa đơn ID: " + invoiceId);

        long newPaid = inv.getPaidAmount() + paidAmount;
        if (newPaid > inv.getTotalAmount()) {
            throw new IllegalArgumentException("Số tiền đóng (" + paidAmount + " đ) cộng với số đã đóng ("
                + inv.getPaidAmount() + " đ) vượt quá tổng hóa đơn (" + inv.getTotalAmount() + " đ).");
        }
        String status = newPaid >= inv.getTotalAmount() ? "PAID" : "PARTIAL";
        String paidDate = "PAID".equals(status) ? DateUtils.today() : (inv.getPaidDate() != null ? inv.getPaidDate() : DateUtils.today());
        invoiceDao.updatePayment(invoiceId, newPaid, status, paidDate);
    }

    public void updateExtraFee(int invoiceId, long extraFee) throws Exception {
        boolean ok = invoiceDao.updateExtraFee(invoiceId, extraFee);
        if (!ok) throw new IllegalArgumentException("Không tìm thấy hóa đơn ID: " + invoiceId);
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
        invoiceDao.delete(id);
    }
}
