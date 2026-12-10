package com.bhm.service;

import com.bhm.dao.*;
import com.bhm.model.*;
import com.bhm.util.DateUtils;

import java.util.*;

public class DashboardService {
    private final RoomDao roomDao = new RoomDao();
    private final ContractDao contractDao = new ContractDao();
    private final InvoiceDao invoiceDao = new InvoiceDao();

    public DashboardStats getStats() {
        DashboardStats stats = new DashboardStats();
        List<Room> all = roomDao.findAll();
        int occupied = (int) all.stream().filter(r -> r.getStatus() == Room.Status.OCCUPIED).count();
        int available = (int) all.stream().filter(r -> r.getStatus() == Room.Status.AVAILABLE).count();
        stats.setTotalRooms(all.size());
        stats.setOccupiedRooms(occupied);
        stats.setAvailableRooms(available);
        stats.setOccupancyRate(all.isEmpty() ? 0 : (occupied * 100.0 / all.size()));
        stats.setMonthlyRevenue(invoiceDao.getMonthlyRevenue(DateUtils.currentMonth()));
        stats.setTotalDebt(invoiceDao.getTotalDebt());
        stats.setExpiringCount(contractDao.findExpiringSoon(30).size());
        return stats;
    }

    public List<InvoiceDetailDTO> getUnpaidInvoices() { return invoiceDao.findUnpaidDTOs(); }

    public List<Room> getUnrecordedRoomsCurrentMonth() {
        return new UtilityReadingDao().findUnrecordedOccupiedRooms(DateUtils.currentMonth());
    }

    public List<ContractViewDTO> getExpiringSoon() { return contractDao.findExpiringSoon(30); }
}
