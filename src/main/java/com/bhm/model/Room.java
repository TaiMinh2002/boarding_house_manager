package com.bhm.model;

public class Room {
    public enum Status { AVAILABLE, OCCUPIED, MAINTENANCE }

    private int     id;
    private Integer buildingId;
    private String  buildingName;
    private String  roomNumber;
    private String  roomType = "STUDIO";
    private int     floor;
    private double  areaSqm;
    private long    basePrice;
    private int     maxOccupants;
    private Status  status;
    private String  note;

    public Room() {}

    public Room(int id, String roomNumber, int floor, double areaSqm, long basePrice,
                int maxOccupants, Status status, String note) {
        this.id = id; this.roomNumber = roomNumber; this.floor = floor;
        this.areaSqm = areaSqm; this.basePrice = basePrice;
        this.maxOccupants = maxOccupants; this.status = status; this.note = note;
    }

    public Room(int id, Integer buildingId, String roomNumber, String roomType, int floor,
                double areaSqm, long basePrice, int maxOccupants, Status status, String note) {
        this.id = id;
        this.buildingId = buildingId;
        this.roomNumber = roomNumber;
        this.roomType = roomType != null ? roomType : "STUDIO";
        this.floor = floor;
        this.areaSqm = areaSqm;
        this.basePrice = basePrice;
        this.maxOccupants = maxOccupants;
        this.status = status;
        this.note = note;
    }

    // Getters & Setters
    public int     getId()              { return id; }
    public void    setId(int id)        { this.id = id; }
    public Integer getBuildingId()      { return buildingId; }
    public void    setBuildingId(Integer buildingId) { this.buildingId = buildingId; }
    public String  getBuildingName()    { return buildingName; }
    public void    setBuildingName(String buildingName) { this.buildingName = buildingName; }
    public String  getRoomNumber()      { return roomNumber; }
    public void    setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }
    public String  getRoomType()        { return roomType; }
    public void    setRoomType(String roomType) { this.roomType = roomType; }
    public int     getFloor()           { return floor; }
    public void    setFloor(int floor)  { this.floor = floor; }
    public double  getAreaSqm()         { return areaSqm; }
    public void    setAreaSqm(double areaSqm) { this.areaSqm = areaSqm; }
    public long    getBasePrice()       { return basePrice; }
    public void    setBasePrice(long basePrice) { this.basePrice = basePrice; }
    public int     getMaxOccupants()    { return maxOccupants; }
    public void    setMaxOccupants(int maxOccupants) { this.maxOccupants = maxOccupants; }
    public Status  getStatus()          { return status; }
    public void    setStatus(Status status) { this.status = status; }
    public String  getNote()            { return note; }
    public void    setNote(String note) { this.note = note; }

    public String getStatusLabel() {
        return switch (status) {
            case AVAILABLE   -> "Trống";
            case OCCUPIED    -> "Đang thuê";
            case MAINTENANCE -> "Bảo trì";
        };
    }

    public static Status fromStatusLabel(String label) {
        if (label == null) return Status.AVAILABLE;
        return switch (label.trim()) {
            case "Đang thuê", "OCCUPIED" -> Status.OCCUPIED;
            case "Bảo trì", "MAINTENANCE" -> Status.MAINTENANCE;
            default -> Status.AVAILABLE;
        };
    }

    public String getRoomTypeLabel() {
        if (roomType == null) return "Studio";
        return switch (roomType.toUpperCase().trim()) {
            case "1PN" -> "1 Phòng ngủ";
            case "2PN" -> "2 Phòng ngủ";
            case "DUPLEX" -> "Duplex";
            case "PENTHOUSE" -> "Penthouse";
            default -> "Studio";
        };
    }

    public static String toRoomTypeCode(String label) {
        if (label == null) return "STUDIO";
        return switch (label.trim()) {
            case "1 Phòng ngủ", "1PN" -> "1PN";
            case "2 Phòng ngủ", "2PN" -> "2PN";
            case "Duplex", "DUPLEX" -> "DUPLEX";
            case "Penthouse", "PENTHOUSE" -> "PENTHOUSE";
            default -> "STUDIO";
        };
    }

    @Override public String toString() {
        if (buildingName != null && !buildingName.isEmpty()) {
            return buildingName + " - " + roomNumber;
        }
        return roomNumber;
    }
}
