package com.bhm.model;

public class RoomAsset {
    public enum Condition {
        TOT("Tốt"),
        KHA("Khá"),
        CAN_SUA("Cần sửa"),
        HONG("Hỏng");

        private final String label;
        Condition(String label) { this.label = label; }
        public String getLabel() { return label; }

        public static Condition fromLabel(String text) {
            if (text == null) return TOT;
            for (Condition c : values()) {
                if (c.name().equalsIgnoreCase(text.trim()) || c.getLabel().equalsIgnoreCase(text.trim())) {
                    return c;
                }
            }
            return TOT;
        }
    }

    private int id;
    private int roomId;
    private String assetName;
    private int quantity;
    private Condition condition;
    private String note;
    private String createdAt;

    public RoomAsset() {
        this.condition = Condition.TOT;
        this.quantity = 1;
    }

    public RoomAsset(int id, int roomId, String assetName, int quantity, Condition condition, String note) {
        this.id = id;
        this.roomId = roomId;
        this.assetName = assetName;
        this.quantity = quantity;
        this.condition = condition != null ? condition : Condition.TOT;
        this.note = note != null ? note : "";
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getRoomId() { return roomId; }
    public void setRoomId(int roomId) { this.roomId = roomId; }

    public String getAssetName() { return assetName; }
    public void setAssetName(String assetName) { this.assetName = assetName; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public Condition getCondition() { return condition; }
    public void setCondition(Condition condition) { this.condition = condition; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}
