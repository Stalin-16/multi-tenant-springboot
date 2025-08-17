package com.task.multitenant.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.task.multitenant.entity.Resource;

import io.lettuce.core.dynamic.annotation.Param;

@Repository
public interface ResourceRepository extends JpaRepository<Resource, Long> {

    Long countByOwnerIdAndTenantId(Long ownerId, String tenantId);


    Optional<Resource> findByIdAndIsDeletedFalse(Long id);

    Page<Resource> findByTenantIdAndIsDeletedFalse(String tenantId, Pageable pageable);

    Long countByTenantId(String tenantId);
    @Query("SELECT r FROM Resource r WHERE r.id = :id AND r.tenantId = :tenantId AND r.isDeleted = false")
    Optional<Resource> findByIdAndTenantId(@Param("id") Long id, @Param("tenantId") String tenantId);

    @Modifying
    @Query("UPDATE Resource r SET r.isDeleted = true WHERE r.id = :id AND r.tenantId = :tenantId")
    void softDelete(@Param("id") Long id, @Param("tenantId") String tenantId);
}
