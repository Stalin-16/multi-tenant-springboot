package com.task.multitenant.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.task.multitenant.dto.request.ResourceRequestDto;
import com.task.multitenant.dto.response.ResourceResponseDto;
import com.task.multitenant.entity.Resource;
import com.task.multitenant.exception.ResourceLimitExceededException;
import com.task.multitenant.repository.ResourceRepository;
import com.task.multitenant.repository.UserRepository;
import com.task.multitenant.security.UserPrincipal;
import com.task.multitenant.service.IAuditService;
import com.task.multitenant.service.IResourceService;

import jakarta.transaction.Transactional;

@Service
public class ResourceServiceImpl implements IResourceService {
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ResourceRepository resourceRepository;

    @Autowired
    private IAuditService auditLogService;

    @Transactional
    @Override
    public Resource createResource(ResourceRequestDto resourceRequest, UserPrincipal currentUser) {
        validateResourceQuota(currentUser);

        Resource resource = new Resource();
        resource.setName(resourceRequest.getName());
        resource.setDescription(resourceRequest.getDescription());
        resource.setOwner(userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new RuntimeException("User not found")));
        resource.setTenantId(currentUser.getTenantId());

        Resource savedResource = resourceRepository.save(resource);

        // Log the action
        auditLogService.logAction(
                currentUser.getId(),
                "CREATED_RESOURCE",
                currentUser.getTenantId());

        return savedResource;
    }

    // Validate resource quota
    private void validateResourceQuota(UserPrincipal currentUser) {
        // Check user resource limit (10 per user)
        long userResourceCount = resourceRepository.countByOwnerIdAndTenantId(
                currentUser.getId(), currentUser.getTenantId());
        if (userResourceCount >= 10) {
            throw new ResourceLimitExceededException("User resource limit reached (max 10)");
        }

        // Check tenant resource limit (500 per tenant)
        long tenantResourceCount = resourceRepository.countByTenantId(currentUser.getTenantId());
        if (tenantResourceCount >= 500) {
            throw new ResourceLimitExceededException("Tenant resource limit reached (max 500)");
        }
    }

    @Override
    public Page<ResourceResponseDto> getAllResources(int page, int size, UserPrincipal currentUser) {
        Pageable pageable = PageRequest.of(page, size, Sort.Direction.DESC, "createdAt");

        return resourceRepository.findByTenantIdAndIsDeletedFalse(currentUser.getTenantId(), pageable)
                .map(this::convertToResponse);
    }

    private ResourceResponseDto convertToResponse(Resource resource) {
        return new ResourceResponseDto(resource);
    }

    @Override
    @Cacheable(value = "resources", key = "#id", unless = "#result == null")
    public ResourceResponseDto getResourceById(Long id) {
        try {
            System.out.println("ID: " + id);
            Resource resource = resourceRepository.findByIdAndIsDeletedFalse(id)
                    .orElseThrow(() -> new RuntimeException("Resource not found"));
            return convertToResponse(resource);
        } catch (Exception e) {
            throw new RuntimeException("Resource not found");
        }
    }

    @Override
    @CacheEvict(value = "resources", key = "#id")
    public ResourceResponseDto updateResource(Long id, ResourceRequestDto resourceRequestDto,
            UserPrincipal currentUser) {
        Resource resource = resourceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Resource not found with id: " + id));

        resource.setName(resourceRequestDto.getName());
        resource.setDescription(resourceRequestDto.getDescription());

        Resource updatedResource = resourceRepository.save(resource);

        auditLogService.logAction(
                currentUser.getId(),
                "UPDATED_RESOURCE",
                currentUser.getTenantId());

        return convertToResponse(updatedResource);
    }

    @Override
    @CacheEvict(value = "resources", key = "#id")
    public boolean deleteResource(Long id, UserPrincipal currentUser) {
        try {
            Resource resource = resourceRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Resource not found with id: " + id));

            resource.setDeleted(true);
            resourceRepository.save(resource);

            auditLogService.logAction(
                    currentUser.getId(),
                    "DELETED_RESOURCE",
                    currentUser.getTenantId());
            return true;
        } catch (Exception e) {
            return false;
        }
    }

}
