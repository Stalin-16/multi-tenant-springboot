package com.task.multitenant.service.impl;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.task.multitenant.dto.request.UserRequest;
import com.task.multitenant.entity.Tenant;
import com.task.multitenant.entity.User;
import com.task.multitenant.repository.TenantRepository;
import com.task.multitenant.repository.UserRepository;
import com.task.multitenant.security.UserPrincipal;
import com.task.multitenant.service.IAuditService;
import com.task.multitenant.service.IUserService;
import com.task.multitenant.tenant.TenantContext;

@Service
public class UserServicesImpl implements IUserService, UserDetailsService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TenantRepository tenantRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private IAuditService auditLogService;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with username: " + username));

        return new UserPrincipal(
                user.getId(),
                user.getTenantId(),
                user.getRole(),
                user.getUsername(),
                user.getPassword());
    }

    @Override
    public UserPrincipal loadUserById(Long id) {
        Optional<User> optionalUser = userRepository.findByIdAndIsDeletedFalse(id);

        if (optionalUser.isEmpty()) {
            throw new UsernameNotFoundException("User not found with id: " + id);
        }

        User user = optionalUser.get();

        return new UserPrincipal(
                user.getId(),
                user.getTenantId(),
                user.getRole(),
                user.getUsername(),
                user.getPassword());
    }

    @Override
    public User createUser(UserRequest userRequest) {
        if (!userRequest.getPassword().equals(userRequest.getConfirmPassword())) {
            throw new IllegalStateException("Passwords do not match");
        }
        System.out.println("userRequest.getTenantId(): " + userRequest.getTenantId());
          Tenant tenant = tenantRepository.findByName(userRequest.getTenantId())
            .orElseThrow(() -> new IllegalArgumentException("Tenant not found: " + userRequest.getTenantId()));

        UserPrincipal currentUser = (UserPrincipal) SecurityContextHolder.getContext().getAuthentication()
                .getPrincipal();

        User user = new User();
        user.setUsername(userRequest.getUsername());
        user.setPassword(passwordEncoder.encode(userRequest.getPassword()));
        user.setRole(userRequest.getRole());
        user.setTenantId(tenant.getName());

        try {
            user = userRepository.save(user);
        } catch (DataIntegrityViolationException e) {
            throw new IllegalStateException("User already exists in this tenant", e);
        }

        auditLogService.logAction(
                currentUser.getId(),
                "CREATED_USER",
                currentUser.getTenantId());

        // Optional: clear only if you're not using request scope tenant context
        TenantContext.clear();

        return user;
    }

    @Override
    public boolean deleteUser(Long userId, String tenantSchema) {
        TenantContext.setCurrentTenant(tenantSchema);
        try {
            User user = userRepository.findByIdAndIsDeletedFalse(userId)
                    .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + userId));
            user.setDeleted(true);
            userRepository.save(user);
            UserPrincipal currentUser = (UserPrincipal) SecurityContextHolder.getContext().getAuthentication()
                    .getPrincipal();

            // Audit log
            auditLogService.logAction(
                    currentUser.getId(),
                    "DELETED_USER",
                    currentUser.getTenantId());
            return true;
        } catch (Exception e) {
            return false;
        } finally {
            TenantContext.clear();
        }
    }
}
