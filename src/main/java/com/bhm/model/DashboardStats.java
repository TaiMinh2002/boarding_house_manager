package com.bhm.model;

public class DashboardStats {
    private int    totalRooms;
    private int    occupiedRooms;
    private int    availableRooms;
    private double occupancyRate;
    private long   monthlyRevenue;
    private long   totalDebt;
    private int    expiringCount;

    public int    getTotalRooms()     { return totalRooms; }
    public void   setTotalRooms(int v){ this.totalRooms = v; }
    public int    getOccupiedRooms()  { return occupiedRooms; }
    public void   setOccupiedRooms(int v) { this.occupiedRooms = v; }
    public int    getAvailableRooms() { return availableRooms; }
    public void   setAvailableRooms(int v){ this.availableRooms = v; }
    public double getOccupancyRate()  { return occupancyRate; }
    public void   setOccupancyRate(double v) { this.occupancyRate = v; }
    public long   getMonthlyRevenue() { return monthlyRevenue; }
    public void   setMonthlyRevenue(long v) { this.monthlyRevenue = v; }
    public long   getTotalDebt()      { return totalDebt; }
    public void   setTotalDebt(long v){ this.totalDebt = v; }
    public int    getExpiringCount()  { return expiringCount; }
    public void   setExpiringCount(int v) { this.expiringCount = v; }
}
