package com.bhm.service;

import com.bhm.dao.RoomDao;
import com.bhm.model.Room;
import com.bhm.util.ValidationUtils;

import java.util.List;

public class RoomService {
    private final RoomDao roomDao = new RoomDao();

    public List<Room> getAllRooms() { return roomDao.findAll(); }

    public Room getRoomById(int id) { return roomDao.findById(id); }

    public List<Room> getRoomsByStatus(Room.Status status) { return roomDao.findByStatus(status); }

    public List<Room> getAvailableRooms() { return roomDao.findAvailable(); }

    public void addRoom(Room room) throws Exception {
        validateRoom(room, 0);
        roomDao.insert(room);
    }

    public void updateRoom(Room room) throws Exception {
        validateRoom(room, room.getId());
        roomDao.update(room);
    }

    public void deleteRoom(int id) throws Exception {
        if (roomDao.hasActiveContract(id)) {
            throw new Exception("Không thể xóa phòng đang có hợp đồng hoạt động!");
        }
        roomDao.delete(id);
    }

    private void validateRoom(Room room, int excludeId) {
        ValidationUtils.requireNotBlank(room.getRoomNumber(), "Mã phòng");
        if (room.getBasePrice() <= 0) throw new IllegalArgumentException("Giá thuê phải lớn hơn 0.");
        if (room.getFloor() <= 0) throw new IllegalArgumentException("Tầng phải lớn hơn 0.");
        if (roomDao.existsByRoomNumber(room.getRoomNumber(), excludeId)) {
            throw new IllegalArgumentException("Mã phòng \"" + room.getRoomNumber() + "\" đã tồn tại.");
        }
    }
}
