package com.task.multitenant.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.task.multitenant.entity.User;
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);

    Page<User> findByTenantIdAndIsDeletedFalse(String tenantId, Pageable pageable);

    Optional<User> findByIdAndIsDeletedFalse(Long id);

    boolean existsByUsername(String username);
}
