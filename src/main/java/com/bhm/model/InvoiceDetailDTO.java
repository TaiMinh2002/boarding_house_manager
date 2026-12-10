package com.bhm.model;

public class InvoiceDetailDTO {
    private int    invoiceId;
    private int    contractId;
    private String roomNumber;
    private String tenantName;
    private String billingMonth;
    private long   roomFee;
    private long   electricFee;
    private long   waterFee;
    private long   serviceFee;
    private long   extraFee;
    private long   totalAmount;
    private long   paidAmount;
    private long   remaining;
    private String status;
    private double oldElectric;
    private double newElectric;
    private double oldWater;
    private double newWater;
    private String paidDate;
    private String note;

    public InvoiceDetailDTO() {}

    public int    getInvoiceId()     { return invoiceId; }
    public void   setInvoiceId(int v){ this.invoiceId = v; }
    public int    getContractId()    { return contractId; }
    public void   setContractId(int v){ this.contractId = v; }
    public String getRoomNumber()    { return roomNumber; }
    public void   setRoomNumber(String v) { this.roomNumber = v; }
    public String getTenantName()    { return tenantName; }
    public void   setTenantName(String v) { this.tenantName = v; }
    public String getBillingMonth()  { return billingMonth; }
    public void   setBillingMonth(String v) { this.billingMonth = v; }
    public long   getRoomFee()       { return roomFee; }
    public void   setRoomFee(long v) { this.roomFee = v; }
    public long   getElectricFee()   { return electricFee; }
    public void   setElectricFee(long v) { this.electricFee = v; }
    public long   getWaterFee()      { return waterFee; }
    public void   setWaterFee(long v){ this.waterFee = v; }
    public long   getServiceFee()    { return serviceFee; }
    public void   setServiceFee(long v)   { this.serviceFee = v; }
    public long   getExtraFee()      { return extraFee; }
    public void   setExtraFee(long v){ this.extraFee = v; }
    public long   getTotalAmount()   { return totalAmount; }
    public void   setTotalAmount(long v)  { this.totalAmount = v; }
    public long   getPaidAmount()    { return paidAmount; }
    public void   setPaidAmount(long v)   { this.paidAmount = v; }
    public long   getRemaining()     { return remaining; }
    public void   setRemaining(long v)    { this.remaining = v; }
    public String getStatus()        { return status; }
    public void   setStatus(String v){ this.status = v; }
    public double getOldElectric()   { return oldElectric; }
    public void   setOldElectric(double v){ this.oldElectric = v; }
    public double getNewElectric()   { return newElectric; }
    public void   setNewElectric(double v){ this.newElectric = v; }
    public double getOldWater()      { return oldWater; }
    public void   setOldWater(double v)   { this.oldWater = v; }
    public double getNewWater()      { return newWater; }
    public void   setNewWater(double v)   { this.newWater = v; }
    public String getPaidDate()      { return paidDate; }
    public void   setPaidDate(String v)   { this.paidDate = v; }
    public String getNote()          { return note; }
    public void   setNote(String v)  { this.note = v; }

    public String getStatusLabel() {
        return switch (status == null ? "" : status) {
            case "PAID"    -> "Đã thanh toán";
            case "PARTIAL" -> "Thanh toán một phần";
            case "UNPAID"  -> "Chưa thanh toán";
            default -> status;
        };
    }
}
