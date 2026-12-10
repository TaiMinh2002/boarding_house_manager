package com.bhm.model;

public class Contract {
    public enum Status { ACTIVE, EXPIRED, TERMINATED }

    private int    id;
    private int    roomId;
    private int    tenantId;
    private String startDate;
    private String endDate;
    private long   agreedPrice;
    private long   depositAmount;
    private int    numOccupants;
    private Status status;
    private String note;

    public Contract() {}

    public int    getId()            { return id; }
    public void   setId(int id)      { this.id = id; }
    public int    getRoomId()        { return roomId; }
    public void   setRoomId(int r)   { this.roomId = r; }
    public int    getTenantId()      { return tenantId; }
    public void   setTenantId(int t) { this.tenantId = t; }
    public String getStartDate()     { return startDate; }
    public void   setStartDate(String s) { this.startDate = s; }
    public String getEndDate()       { return endDate; }
    public void   setEndDate(String e)   { this.endDate = e; }
    public long   getAgreedPrice()   { return agreedPrice; }
    public void   setAgreedPrice(long p) { this.agreedPrice = p; }
    public long   getDepositAmount() { return depositAmount; }
    public void   setDepositAmount(long d) { this.depositAmount = d; }
    public int    getNumOccupants()  { return numOccupants; }
    public void   setNumOccupants(int n) { this.numOccupants = n; }
    public Status getStatus()        { return status; }
    public void   setStatus(Status s) { this.status = s; }
    public String getNote()          { return note; }
    public void   setNote(String n)  { this.note = n; }

    public String getStatusLabel() {
        return switch (status) {
            case ACTIVE     -> "Đang hiệu lực";
            case EXPIRED    -> "Hết hạn";
            case TERMINATED -> "Đã thanh lý";
        };
    }

    public static Status fromStatusLabel(String label) {
        if (label == null) return Status.ACTIVE;
        return switch (label.trim()) {
            case "Hết hạn", "EXPIRED" -> Status.EXPIRED;
            case "Đã thanh lý", "TERMINATED" -> Status.TERMINATED;
            default -> Status.ACTIVE;
        };
    }
}
