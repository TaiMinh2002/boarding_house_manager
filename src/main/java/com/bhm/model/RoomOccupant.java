package com.bhm.model;

public class RoomOccupant {
    private int id;
    private int contractId;
    private String fullName;
    private String cccd;
    private String phone;
    private String relationship;
    private String licensePlate;
    private String createdAt;

    public RoomOccupant() {}

    public RoomOccupant(int id, int contractId, String fullName, String cccd, String phone, String relationship, String licensePlate) {
        this.id = id;
        this.contractId = contractId;
        this.fullName = fullName;
        this.cccd = cccd != null ? cccd : "";
        this.phone = phone != null ? phone : "";
        this.relationship = relationship != null ? relationship : "";
        this.licensePlate = licensePlate != null ? licensePlate : "";
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getContractId() { return contractId; }
    public void setContractId(int contractId) { this.contractId = contractId; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getCccd() { return cccd; }
    public void setCccd(String cccd) { this.cccd = cccd; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getRelationship() { return relationship; }
    public void setRelationship(String relationship) { this.relationship = relationship; }

    public String getLicensePlate() { return licensePlate; }
    public void setLicensePlate(String licensePlate) { this.licensePlate = licensePlate; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}
