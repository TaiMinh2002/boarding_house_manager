package com.bhm.service;

import com.bhm.dao.BuildingDao;
import com.bhm.dao.RoomDao;
import com.bhm.model.Building;
import com.bhm.model.Room;
import com.bhm.util.ValidationUtils;

import java.util.ArrayList;
import java.util.List;

public class BuildingService {
    private final BuildingDao buildingDao = new BuildingDao();
    private final RoomDao roomDao = new RoomDao();

    public List<Building> getAllBuildings() {
        return buildingDao.findAll();
    }

    public Building getBuildingById(int id) {
        return buildingDao.findById(id);
    }

    public Building getBuildingByName(String name) {
        if (name == null || name.trim().isEmpty()) return null;
        return buildingDao.findByName(name.trim());
    }

    public int addBuilding(Building b) throws Exception {
        validateBuilding(b, 0);
        int id = buildingDao.insert(b);
        b.setId(id);
        return id;
    }

    public void updateBuilding(Building b) throws Exception {
        validateBuilding(b, b.getId());
        buildingDao.update(b);
    }

    public void deleteBuilding(int id) throws Exception {
        int roomCount = buildingDao.countRooms(id);
        if (roomCount > 0) {
            throw new Exception("Không thể xóa tòa nhà đang có " + roomCount + " căn hộ/phòng trực thuộc! Hãy chuyển hoặc xóa các căn hộ trước.");
        }
        buildingDao.delete(id);
    }

    public int generateRoomsForBuilding(int buildingId, int floors, int roomsPerFloor,
                                        long basePrice, double area, String roomType,
                                        String prefix) throws Exception {
        if (floors <= 0) throw new IllegalArgumentException("Số tầng phải lớn hơn 0.");
        if (roomsPerFloor <= 0) throw new IllegalArgumentException("Số căn mỗi tầng phải lớn hơn 0.");
        if (basePrice <= 0) throw new IllegalArgumentException("Giá thuê mặc định phải lớn hơn 0.");
        if (area <= 0) area = 25.0;

        Building b = getBuildingById(buildingId);
        if (b == null) throw new IllegalArgumentException("Tòa nhà không tồn tại (ID: " + buildingId + ").");

        String pfx = (prefix != null) ? prefix.trim() : "";
        String typeCode = Room.toRoomTypeCode(roomType);

        List<Room> newRooms = new ArrayList<>();
        List<String> duplicateNumbers = new ArrayList<>();

        for (int f = 1; f <= floors; f++) {
            for (int r = 1; r <= roomsPerFloor; r++) {
                String roomNumber = pfx.isEmpty() 
                    ? String.format("%d%02d", f, r)
                    : String.format("%s%d%02d", pfx, f, r);

                if (roomDao.existsByRoomNumber(roomNumber, 0)) {
                    duplicateNumbers.add(roomNumber);
                } else {
                    Room room = new Room();
                    room.setBuildingId(buildingId);
                    room.setRoomNumber(roomNumber);
                    room.setRoomType(typeCode);
                    room.setFloor(f);
                    room.setAreaSqm(area);
                    room.setBasePrice(basePrice);
                    room.setMaxOccupants(2);
                    room.setStatus(Room.Status.AVAILABLE);
                    room.setNote("Căn hộ tầng " + f);
                    newRooms.add(room);
                }
            }
        }

        if (!duplicateNumbers.isEmpty()) {
            String sample = String.join(", ", duplicateNumbers.stream().limit(5).toList());
            if (duplicateNumbers.size() > 5) sample += "... (tổng cộng " + duplicateNumbers.size() + " căn trùng)";
            throw new IllegalArgumentException("Không thể tạo các căn hộ do mã căn sau đã tồn tại trong hệ thống: " 
                + sample + "\n👉 Gợi ý: Hãy nhập thêm Tiền tố mã căn (ví dụ: A, B, T1, P-...) để phân biệt giữa các tòa nhà.");
        }

        int count = 0;
        for (Room r : newRooms) {
            roomDao.insert(r);
            count++;
        }
        return count;
    }

    private void validateBuilding(Building b, int excludeId) {
        ValidationUtils.requireNotBlank(b.getName(), "Tên tòa nhà");
        if (b.getFloors() <= 0) {
            throw new IllegalArgumentException("Số tầng phải lớn hơn 0.");
        }
        if (buildingDao.existsByName(b.getName(), excludeId)) {
            throw new IllegalArgumentException("Tên tòa nhà \"" + b.getName() + "\" đã tồn tại trong hệ thống.");
        }
    }
}
