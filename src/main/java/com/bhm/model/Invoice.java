package com.bhm.model;

public class Invoice {
    public enum Status { UNPAID, PARTIAL, PAID }

    private int     id;
    private int     contractId;
    private Integer readingId;
    private String  billingMonth;
    private long    roomFee;
    private long    electricFee;
    private long    waterFee;
    private long    serviceFee;
    private long    extraFee;
    private long    totalAmount;
    private long    paidAmount;
    private Status  status;
    private String  paidDate;
    private String  note;

    public Invoice() {}

    public int     getId()           { return id; }
    public void    setId(int id)     { this.id = id; }
    public int     getContractId()   { return contractId; }
    public void    setContractId(int c) { this.contractId = c; }
    public Integer getReadingId()    { return readingId; }
    public void    setReadingId(Integer r) { this.readingId = r; }
    public String  getBillingMonth() { return billingMonth; }
    public void    setBillingMonth(String m) { this.billingMonth = m; }
    public long    getRoomFee()      { return roomFee; }
    public void    setRoomFee(long v){ this.roomFee = v; }
    public long    getElectricFee()  { return electricFee; }
    public void    setElectricFee(long v) { this.electricFee = v; }
    public long    getWaterFee()     { return waterFee; }
    public void    setWaterFee(long v)    { this.waterFee = v; }
    public long    getServiceFee()   { return serviceFee; }
    public void    setServiceFee(long v)  { this.serviceFee = v; }
    public long    getExtraFee()     { return extraFee; }
    public void    setExtraFee(long v)    { this.extraFee = v; }
    public long    getTotalAmount()  { return totalAmount; }
    public void    setTotalAmount(long v) { this.totalAmount = v; }
    public long    getPaidAmount()   { return paidAmount; }
    public void    setPaidAmount(long v)  { this.paidAmount = v; }
    public Status  getStatus()       { return status; }
    public void    setStatus(Status s)    { this.status = s; }
    public String  getPaidDate()     { return paidDate; }
    public void    setPaidDate(String d)  { this.paidDate = d; }
    public String  getNote()         { return note; }
    public void    setNote(String n) { this.note = n; }

    public long    getRemaining()    { return totalAmount - paidAmount; }

    public String getStatusLabel() {
        return switch (status) {
            case UNPAID  -> "Chưa thanh toán";
            case PARTIAL -> "Thanh toán một phần";
            case PAID    -> "Đã thanh toán";
        };
    }

    public static Status fromStatusLabel(String label) {
        if (label == null) return Status.UNPAID;
        return switch (label.trim()) {
            case "Đã thanh toán", "PAID" -> Status.PAID;
            case "Thanh toán một phần", "PARTIAL" -> Status.PARTIAL;
            default -> Status.UNPAID;
        };
    }
}
