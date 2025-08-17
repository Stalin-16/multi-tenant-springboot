package com.task.multitenant.service.impl;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.task.multitenant.entity.AuditLog;
import com.task.multitenant.repository.AuditLogRepository;
import com.task.multitenant.repository.UserRepository;
import com.task.multitenant.service.IAuditService;

@Service
public class AuditServiceImpl implements IAuditService {

    @Autowired
    private AuditLogRepository auditLogRepository;
    @Autowired
    private UserRepository userRepository;

    @Override
    public void logAction(Long userId, String action, String tenantId) {
        try {
            // Save audit log
            AuditLog auditLog = new AuditLog();
            auditLog.setUser(userRepository.findById(userId).get());
            auditLog.setAction(action);
            auditLog.setTenantId(tenantId);
            auditLog.setTimestamp(LocalDateTime.now());
            auditLogRepository.save(auditLog);
        } catch (Exception e) {

        }
    }

    @Override
    public List<AuditLog> getLogsByTenant(String tenantId) {
        return auditLogRepository.findByTenantIdOrderByTimestampDesc(tenantId);
    }

    @Override
    public Page<AuditLog> getLogsByTenant(String tenantId, Pageable pageable) {
        return auditLogRepository.findByTenantIdOrderByTimestampDesc(tenantId, pageable);
    }

}
