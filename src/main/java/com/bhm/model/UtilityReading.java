package com.bhm.model;

public class UtilityReading {
    private int    id;
    private int    roomId;
    private String billingMonth;
    private double oldElectric;
    private double newElectric;
    private double oldWater;
    private double newWater;
    private String recordedDate;

    public UtilityReading() {}

    public int    getId()            { return id; }
    public void   setId(int id)      { this.id = id; }
    public int    getRoomId()        { return roomId; }
    public void   setRoomId(int r)   { this.roomId = r; }
    public String getBillingMonth()  { return billingMonth; }
    public void   setBillingMonth(String m) { this.billingMonth = m; }
    public double getOldElectric()   { return oldElectric; }
    public void   setOldElectric(double v)  { this.oldElectric = v; }
    public double getNewElectric()   { return newElectric; }
    public void   setNewElectric(double v)  { this.newElectric = v; }
    public double getOldWater()      { return oldWater; }
    public void   setOldWater(double v)     { this.oldWater = v; }
    public double getNewWater()      { return newWater; }
    public void   setNewWater(double v)     { this.newWater = v; }
    public String getRecordedDate()  { return recordedDate; }
    public void   setRecordedDate(String d) { this.recordedDate = d; }
}
