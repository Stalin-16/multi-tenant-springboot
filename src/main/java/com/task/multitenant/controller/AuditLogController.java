package com.task.multitenant.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.task.multitenant.dto.response.CommonResponse;
import com.task.multitenant.entity.AuditLog;
import com.task.multitenant.security.UserPrincipal;
import com.task.multitenant.service.IAuditService;

@RestController
@RequestMapping("/audit-logs")
@PreAuthorize("hasRole('ADMIN')") // Only admin can view logs
public class AuditLogController {

    @Autowired
    private IAuditService auditLogService;

    @GetMapping
    public ResponseEntity<CommonResponse> getAuditLogs(
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "20") int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("timestamp").descending());
        UserPrincipal currentUser = (UserPrincipal) SecurityContextHolder.getContext().getAuthentication()
                .getPrincipal();

        Page<AuditLog> logs = auditLogService.getLogsByTenant(currentUser.getTenantId(), pageable);

        CommonResponse res = new CommonResponse();
        res.setStatus(HttpStatus.OK.value());
        res.setMessage("Audit logs fetched successfully");
        res.setData(logs);

        return new ResponseEntity<>(res, HttpStatus.OK);
    }
}
