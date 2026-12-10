package com.bhm.model;

public class Building {
    private int id;
    private String name;
    private String address;
    private int floors;
    private String description;
    private String createdAt;
    private int roomCount;

    public Building() {}

    public Building(int id, String name, String address, int floors, String description) {
        this.id = id;
        this.name = name;
        this.address = address;
        this.floors = floors;
        this.description = description;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public int getFloors() { return floors; }
    public void setFloors(int floors) { this.floors = floors; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public int getRoomCount() { return roomCount; }
    public void setRoomCount(int roomCount) { this.roomCount = roomCount; }

    @Override
    public String toString() {
        return name;
    }
}
