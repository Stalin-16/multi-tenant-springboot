package com.task.multitenant.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.task.multitenant.dto.request.ResourceRequestDto;
import com.task.multitenant.dto.response.CommonResponse;
import com.task.multitenant.dto.response.ResourceResponseDto;
import com.task.multitenant.entity.Resource;
import com.task.multitenant.security.UserPrincipal;
import com.task.multitenant.service.IResourceService;

@RestController
@RequestMapping("/resources")
public class ResourceController {

        @Autowired
        private IResourceService resourceService;

        @GetMapping
        @PreAuthorize("hasRole('EMPLOYEE')")
        public ResponseEntity<CommonResponse> getAllResources(
                        @RequestParam(value = "page", defaultValue = "0") int page,
                        @RequestParam(value = "size", defaultValue = "10") int size) {
                Page<ResourceResponseDto> resources = resourceService.getAllResources(page, size,
                                (UserPrincipal) SecurityContextHolder.getContext().getAuthentication().getPrincipal());

                return ResponseEntity.ok(
                                CommonResponse.ofPage(
                                                HttpStatus.OK.value(),
                                                "Resources fetched successfully",
                                                resources));
        }

        @PostMapping
        @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
        public ResponseEntity<CommonResponse> createResource(
                        @Validated @RequestBody ResourceRequestDto resourceRequest) {
                Resource resource = resourceService.createResource(
                                resourceRequest,
                                (UserPrincipal) SecurityContextHolder.getContext().getAuthentication().getPrincipal());
                CommonResponse res = new CommonResponse();
                res.setStatus(HttpStatus.CREATED.value());
                res.setMessage("Resource created successfully");
                res.setData(resource);
                return new ResponseEntity<>(res, HttpStatus.CREATED);
        }

        @GetMapping("/{id}")
        @PreAuthorize("hasRole('EMPLOYEE')")
        @Cacheable(value = "resources", key = "#id", unless = "#result == null")
        public ResponseEntity<CommonResponse> getResourceById(@PathVariable("id") Long id) {
                ResourceResponseDto responseDto = resourceService.getResourceById(id);
                CommonResponse res = new CommonResponse();
                res.setStatus(HttpStatus.CREATED.value());
                res.setMessage("Resources fetched successfully");
                res.setData(responseDto);
                return new ResponseEntity<>(res, HttpStatus.CREATED);
        }

        @PutMapping("/{id}")
        @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
        public ResponseEntity<CommonResponse> updateResource(@PathVariable("id") Long id,
                        @Validated @RequestBody ResourceRequestDto resourceRequest) {
                ResourceResponseDto resource = resourceService.updateResource(id, resourceRequest,
                                (UserPrincipal) SecurityContextHolder.getContext().getAuthentication().getPrincipal());
                CommonResponse res = new CommonResponse();
                res.setStatus(HttpStatus.CREATED.value());
                res.setMessage("Resource updated successfully");
                res.setData(resource);
                return new ResponseEntity<>(res, HttpStatus.CREATED);
        }

        @DeleteMapping("/{id}")
        @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
        public ResponseEntity<CommonResponse> deleteResource(
                        @PathVariable("id") Long id) {

                boolean isDeleted = resourceService.deleteResource(id,
                                (UserPrincipal) SecurityContextHolder.getContext().getAuthentication().getPrincipal());

                CommonResponse res = new CommonResponse();
                res.setStatus(HttpStatus.OK.value());
                res.setMessage("Resource deleted successfully (soft delete)");
                res.setData(isDeleted);

                return new ResponseEntity<>(res, HttpStatus.OK);
        }

}
