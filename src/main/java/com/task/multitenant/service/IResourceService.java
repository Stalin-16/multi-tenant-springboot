package com.task.multitenant.service;

import org.springframework.data.domain.Page;

import com.task.multitenant.dto.request.ResourceRequestDto;
import com.task.multitenant.dto.response.ResourceResponseDto;
import com.task.multitenant.entity.Resource;
import com.task.multitenant.security.UserPrincipal;

public interface IResourceService {
   Resource createResource(ResourceRequestDto resourceRequestDto, UserPrincipal currentUser);

   //Update resource by id
   ResourceResponseDto updateResource(Long id, ResourceRequestDto resourceRequestDto, UserPrincipal currentUser);

   // Get all resources
   Page<ResourceResponseDto> getAllResources(int page, int size, UserPrincipal currentUser);

   // Get resource by id
   ResourceResponseDto getResourceById(Long id);

   //Delete resource by id
   boolean deleteResource(Long userId, UserPrincipal currentUser);
}
