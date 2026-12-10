package com.bhm.service;

import com.bhm.dao.RoomAssetDao;
import com.bhm.model.RoomAsset;
import com.bhm.util.ValidationUtils;

import java.util.List;

public class RoomAssetService {
    private final RoomAssetDao assetDao = new RoomAssetDao();

    public List<RoomAsset> getAssetsByRoomId(int roomId) {
        return assetDao.findByRoomId(roomId);
    }

    public RoomAsset getAssetById(int id) {
        return assetDao.findById(id);
    }

    public void addAsset(RoomAsset a) throws Exception {
        validateAsset(a);
        assetDao.insert(a);
    }

    public void updateAsset(RoomAsset a) throws Exception {
        validateAsset(a);
        assetDao.update(a);
    }

    public void deleteAsset(int id) {
        assetDao.delete(id);
    }

    private void validateAsset(RoomAsset a) {
        ValidationUtils.requireNotBlank(a.getAssetName(), "Tên trang thiết bị");
        if (a.getQuantity() <= 0) {
            throw new IllegalArgumentException("Số lượng thiết bị phải lớn hơn 0.");
        }
    }
}
