package com.task.multitenant.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.task.multitenant.entity.AuditLog;
@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
      List<AuditLog> findByTenantIdOrderByTimestampDesc(String tenantId);

    Page<AuditLog> findByTenantIdOrderByTimestampDesc(String tenantId, Pageable pageable);
}
