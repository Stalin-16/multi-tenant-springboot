package com.task.multitenant.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.task.multitenant.entity.AuditLog;
public interface IAuditService {
    void logAction(Long userId, String action, String tenantId);
    List<AuditLog> getLogsByTenant(String tenantId);
    Page<AuditLog> getLogsByTenant(String tenantId, Pageable pageable);
}
