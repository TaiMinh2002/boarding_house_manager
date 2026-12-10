package com.bhm.service;

import com.bhm.dao.RoomOccupantDao;
import com.bhm.model.RoomOccupant;
import com.bhm.util.ValidationUtils;

import java.util.List;

public class RoomOccupantService {
    private final RoomOccupantDao occupantDao = new RoomOccupantDao();

    public List<RoomOccupant> getOccupantsByContractId(int contractId) {
        return occupantDao.findByContractId(contractId);
    }

    public RoomOccupant getOccupantById(int id) {
        return occupantDao.findById(id);
    }

    public void addOccupant(RoomOccupant o) throws Exception {
        validateOccupant(o);
        occupantDao.insert(o);
    }

    public void updateOccupant(RoomOccupant o) throws Exception {
        validateOccupant(o);
        occupantDao.update(o);
    }

    public void deleteOccupant(int id) {
        occupantDao.delete(id);
    }

    private void validateOccupant(RoomOccupant o) {
        ValidationUtils.requireNotBlank(o.getFullName(), "Họ và tên người ở ghép");
        if (o.getCccd() != null && !o.getCccd().trim().isEmpty()) {
            String cccd = o.getCccd().trim();
            if (!cccd.matches("\\d{9}|\\d{12}")) {
                throw new IllegalArgumentException("CCCD/CMND phải có 9 hoặc 12 chữ số.");
            }
        }
    }
}
