package com.bhm.model;

public class TerminationSettlementDTO {
    private int    contractId;
    private int    roomId;
    private String roomNumber;
    private String tenantName;
    private String startDate;
    private String endDate;
    private long   agreedPrice;
    private long   depositAmount;
    private long   unpaidDebt;
    private long   netRefund; // depositAmount - unpaidDebt (dương = trả khách, âm = khách phải nộp thêm)
    private boolean completed;
    private String terminationDate;
    private String note;

    public TerminationSettlementDTO() {}

    public int    getContractId()    { return contractId; }
    public void   setContractId(int v){ this.contractId = v; }
    public int    getRoomId()        { return roomId; }
    public void   setRoomId(int v)   { this.roomId = v; }
    public String getRoomNumber()    { return roomNumber; }
    public void   setRoomNumber(String v){ this.roomNumber = v; }
    public String getTenantName()    { return tenantName; }
    public void   setTenantName(String v){ this.tenantName = v; }
    public String getStartDate()     { return startDate; }
    public void   setStartDate(String v){ this.startDate = v; }
    public String getEndDate()       { return endDate; }
    public void   setEndDate(String v){ this.endDate = v; }
    public long   getAgreedPrice()   { return agreedPrice; }
    public void   setAgreedPrice(long v){ this.agreedPrice = v; }
    public long   getDepositAmount() { return depositAmount; }
    public void   setDepositAmount(long v){ this.depositAmount = v; }
    public long   getUnpaidDebt()    { return unpaidDebt; }
    public void   setUnpaidDebt(long v){ this.unpaidDebt = v; }
    public long   getNetRefund()     { return netRefund; }
    public void   setNetRefund(long v){ this.netRefund = v; }
    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean v) { completed = v; }
    public String getTerminationDate() { return terminationDate; }
    public void setTerminationDate(String v) { terminationDate = v; }
    public String getNote() { return note; }
    public void setNote(String v) { note = v; }
}
