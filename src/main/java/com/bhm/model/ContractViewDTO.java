package com.bhm.model;

public class ContractViewDTO {
    private int    contractId;
    private String roomNumber;
    private String tenantName;
    private String startDate;
    private String endDate;
    private long   agreedPrice;
    private long   depositAmount;
    private int    numOccupants;
    private String status;
    private String note;

    public ContractViewDTO() {}

    public int    getContractId()    { return contractId; }
    public void   setContractId(int v){ this.contractId = v; }
    public String getRoomNumber()    { return roomNumber; }
    public void   setRoomNumber(String v) { this.roomNumber = v; }
    public String getTenantName()    { return tenantName; }
    public void   setTenantName(String v) { this.tenantName = v; }
    public String getStartDate()     { return startDate; }
    public void   setStartDate(String v)  { this.startDate = v; }
    public String getEndDate()       { return endDate; }
    public void   setEndDate(String v)    { this.endDate = v; }
    public long   getAgreedPrice()   { return agreedPrice; }
    public void   setAgreedPrice(long v)  { this.agreedPrice = v; }
    public long   getDepositAmount() { return depositAmount; }
    public void   setDepositAmount(long v){ this.depositAmount = v; }
    public int    getNumOccupants()  { return numOccupants; }
    public void   setNumOccupants(int v)  { this.numOccupants = v; }
    public String getStatus()        { return status; }
    public void   setStatus(String v){ this.status = v; }
    public String getNote()          { return note; }
    public void   setNote(String v)  { this.note = v; }

    public String getStatusLabel() {
        return switch (status == null ? "" : status) {
            case "ACTIVE"     -> "Đang hiệu lực";
            case "EXPIRED"    -> "Hết hạn";
            case "TERMINATED" -> "Đã thanh lý";
            default -> status;
        };
    }
}
