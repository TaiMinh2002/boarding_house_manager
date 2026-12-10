package com.bhm.model;

public class Tenant {
    private int    id;
    private String fullName;
    private String cccd;
    private String phone;
    private String birthDate;
    private String hometown;
    private String licensePlate;
    private String createdAt;

    public Tenant() {}

    public Tenant(int id, String fullName, String cccd, String phone,
                  String birthDate, String hometown, String licensePlate, String createdAt) {
        this.id = id; this.fullName = fullName; this.cccd = cccd;
        this.phone = phone; this.birthDate = birthDate; this.hometown = hometown;
        this.licensePlate = licensePlate; this.createdAt = createdAt;
    }

    public int    getId()           { return id; }
    public void   setId(int id)     { this.id = id; }
    public String getFullName()     { return fullName; }
    public void   setFullName(String fullName) { this.fullName = fullName; }
    public String getCccd()         { return cccd; }
    public void   setCccd(String cccd) { this.cccd = cccd; }
    public String getPhone()        { return phone; }
    public void   setPhone(String phone) { this.phone = phone; }
    public String getBirthDate()    { return birthDate; }
    public void   setBirthDate(String birthDate) { this.birthDate = birthDate; }
    public String getHometown()     { return hometown; }
    public void   setHometown(String hometown) { this.hometown = hometown; }
    public String getLicensePlate() { return licensePlate; }
    public void   setLicensePlate(String licensePlate) { this.licensePlate = licensePlate; }
    public String getCreatedAt()    { return createdAt; }
    public void   setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    @Override public String toString() { return fullName; }
}
