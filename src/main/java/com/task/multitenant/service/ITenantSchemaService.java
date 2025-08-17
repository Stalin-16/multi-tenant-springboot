package com.task.multitenant.service;

import com.task.multitenant.dto.request.TenantRequest;
import com.task.multitenant.entity.Tenant;

public interface ITenantSchemaService {
     Tenant createTenantSchema(TenantRequest tenantRequest);
    void dropTenantSchema(String schemaName);
}
