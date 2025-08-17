package com.task.multitenant.service.impl;

import java.io.FileNotFoundException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.task.multitenant.dto.request.TenantRequest;
import com.task.multitenant.entity.Role;
import com.task.multitenant.entity.Tenant;
import com.task.multitenant.entity.User;
import com.task.multitenant.repository.TenantRepository;
import com.task.multitenant.repository.UserRepository;
import com.task.multitenant.security.UserPrincipal;
import com.task.multitenant.service.IAuditService;
import com.task.multitenant.service.ITenantSchemaService;
import com.task.multitenant.tenant.TenantContext;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;

@Service
public class TenantSchemaServiceImpl implements ITenantSchemaService {

    @Autowired
    private TenantRepository tenantRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private IAuditService auditLogService;

    @Autowired
    private UserRepository userRepository;

    @Override
    @Transactional
    public Tenant createTenantSchema(TenantRequest tenantRequest) {
        try {
            // Authentication and validation
            UserPrincipal currentUser = (UserPrincipal) SecurityContextHolder.getContext().getAuthentication()
                    .getPrincipal();
            if (tenantRepository.existsByName(tenantRequest.getName())) {
                throw new IllegalStateException(
                        "Tenant with name '" + tenantRequest.getName() + "' already exists");
            }

            // Create tenant record
            Tenant tenant = new Tenant();
            tenant.setName(tenantRequest.getName());
            tenant.setSchemaName("tenant_" + UUID.randomUUID().toString().replace("-", ""));
            tenant = tenantRepository.save(tenant);

            try {
                jdbcTemplate.execute("CREATE DATABASE IF NOT EXISTS `" + tenant.getSchemaName() + "` " +
                        "CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci");
            } catch (Exception e) {
                throw new IllegalStateException(
                        "Failed to create schema for tenant: " + tenant.getSchemaName(), e);
            }

            // 2. Run initial DDL to set up tables
            try {
                executeSqlScriptForSchema(tenant.getSchemaName(), "/db/migration/tenant/V1__init_schema.sql");
                createDefaultAdmin(tenant.getSchemaName(), tenant.getName());
            } catch (Exception e) {
                // Rollback DB and tenant entry if setup fails
                jdbcTemplate.execute("DROP DATABASE IF EXISTS `" + tenant.getSchemaName() + "`");
                tenantRepository.delete(tenant);
                throw new IllegalStateException(
                        "Failed to initialize schema for tenant: " + tenant.getSchemaName(), e);
            }

            // 3. Audit log
            auditLogService.logAction(
                    currentUser.getId(),
                    "CREATED_TENANT: " + tenant.getName(),
                    tenant.getSchemaName());

            return tenant;

        } catch (Exception ex) {
            throw ex;
        }
    }

    public void createDefaultAdmin(String tenantSchemaName, String tenantId) {
        TenantContext.setCurrentTenant(tenantSchemaName);

        User admin = new User();
        admin.setUsername("admin");
        admin.setPassword(passwordEncoder.encode("admin123"));
        admin.setRole(Role.ADMIN);
        admin.setTenantId(tenantId);
        admin.setDeleted(false);

        userRepository.save(admin);
    }

    private void executeSqlScriptForSchema(String schemaName, String sqlFilePath) {
        try {
            jdbcTemplate.execute("USE `" + schemaName + "`");

            System.out.println("Executing SQL script for schema: " + schemaName);

            InputStream inputStream = getClass().getResourceAsStream(sqlFilePath);
            if (inputStream == null) {
                throw new FileNotFoundException("SQL file not found in classpath: " + sqlFilePath);
            }

            String sql = new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
            for (String statement : sql.split(";")) {
                System.out.println("Executing statement: " + statement);
                String trimmed = statement.trim();
                if (!trimmed.isEmpty()) {
                    try {
                        jdbcTemplate.execute(trimmed);
                    } catch (Exception e) {
                        throw new IllegalStateException("Failed to execute SQL: " + trimmed, e);
                    }
                }
            }

        } catch (Exception e) {
            e.printStackTrace(); // add this temporarily
            throw new IllegalStateException("Failed to execute SQL script for schema: " + schemaName, e);
        }
    }

    @Override
    public void dropTenantSchema(String tenantId) {

        Tenant tenant = tenantRepository.findByName(tenantId)
                .orElseThrow(() -> new EntityNotFoundException("Tenant not found with id: " + tenantId));

        String schemaName = tenant.getSchemaName();

        // Drop tenant schema/database
        jdbcTemplate.execute("DROP DATABASE IF EXISTS `" + schemaName + "`");

        // Delete tenant record
        tenantRepository.delete(tenant);
    }
}