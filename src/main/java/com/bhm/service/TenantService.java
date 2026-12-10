package com.bhm.service;

import com.bhm.dao.TenantDao;
import com.bhm.model.Tenant;
import com.bhm.util.*;

import java.util.List;

public class TenantService {
    private final TenantDao tenantDao = new TenantDao();

    public List<Tenant> getAllTenants() { return tenantDao.findAll(); }

    public Tenant getTenantById(int id) { return tenantDao.findById(id); }

    public List<Tenant> searchTenants(String keyword) {
        if (keyword == null || keyword.isBlank()) return tenantDao.findAll();
        return tenantDao.search(keyword.trim());
    }

    public List<Object[]> getAllTenantsWithRoom() { return tenantDao.findAllWithRoom(); }

    public void addTenant(Tenant tenant) throws Exception {
        validateTenant(tenant, 0);
        tenant.setCreatedAt(DateUtils.today());
        tenantDao.insert(tenant);
    }

    public void updateTenant(Tenant tenant) throws Exception {
        validateTenant(tenant, tenant.getId());
        tenantDao.update(tenant);
    }

    public void deleteTenant(int id) throws Exception {
        if (tenantDao.hasActiveContract(id)) {
            throw new Exception("Không thể xóa khách đang có hợp đồng hoạt động!");
        }
        tenantDao.delete(id);
    }

    private void validateTenant(Tenant tenant, int excludeId) {
        ValidationUtils.requireNotBlank(tenant.getFullName(), "Họ tên");
        ValidationUtils.requireNotBlank(tenant.getCccd(), "CCCD/CMND");
        ValidationUtils.validateCccd(tenant.getCccd());
        ValidationUtils.validatePhone(tenant.getPhone());
        if (tenantDao.existsByCccd(tenant.getCccd(), excludeId)) {
            throw new IllegalArgumentException("CCCD \"" + tenant.getCccd() + "\" đã tồn tại trong hệ thống.");
        }
    }
}
