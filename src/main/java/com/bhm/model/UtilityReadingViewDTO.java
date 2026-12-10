package com.bhm.model;

public class UtilityReadingViewDTO {
    private int     roomId;
    private String  roomNumber;
    private int     contractId;
    private String  tenantName;
    private int     numOccupants;
    private String  billingMonth;
    private double  oldElectric;
    private double  newElectric;
    private double  oldWater;
    private double  newWater;
    private String  recordedDate;
    private boolean recorded;
    private int     readingId;

    public UtilityReadingViewDTO() {}

    public int     getReadingId()     { return readingId; }
    public void    setReadingId(int id){ this.readingId = id; }

    public int     getRoomId()        { return roomId; }
    public void    setRoomId(int r)   { this.roomId = r; }
    public String  getRoomNumber()    { return roomNumber; }
    public void    setRoomNumber(String r) { this.roomNumber = r; }
    public int     getContractId()    { return contractId; }
    public void    setContractId(int c){ this.contractId = c; }
    public String  getTenantName()    { return tenantName; }
    public void    setTenantName(String t){ this.tenantName = t; }
    public int     getNumOccupants()  { return numOccupants; }
    public void    setNumOccupants(int n){ this.numOccupants = n; }
    public String  getBillingMonth()  { return billingMonth; }
    public void    setBillingMonth(String m){ this.billingMonth = m; }
    public double  getOldElectric()   { return oldElectric; }
    public void    setOldElectric(double v){ this.oldElectric = v; }
    public double  getNewElectric()   { return newElectric; }
    public void    setNewElectric(double v){ this.newElectric = v; }
    public double  getOldWater()      { return oldWater; }
    public void    setOldWater(double v){ this.oldWater = v; }
    public double  getNewWater()      { return newWater; }
    public void    setNewWater(double v){ this.newWater = v; }
    public String  getRecordedDate()  { return recordedDate; }
    public void    setRecordedDate(String d){ this.recordedDate = d; }
    public boolean isRecorded()       { return recorded; }
    public void    setRecorded(boolean r){ this.recorded = r; }

    public double getElectricUsage()  { return Math.max(0, newElectric - oldElectric); }
    public double getWaterUsage()     { return Math.max(0, newWater - oldWater); }
    public String getStatusLabel()    { return recorded ? "Đã chốt" : "Chưa chốt"; }
}
