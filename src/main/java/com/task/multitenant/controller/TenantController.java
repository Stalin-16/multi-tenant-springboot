package com.task.multitenant.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.task.multitenant.dto.request.TenantRequest;
import com.task.multitenant.dto.response.CommonResponse;
import com.task.multitenant.entity.Tenant;
import com.task.multitenant.service.ITenantSchemaService;

@RestController
@RequestMapping("/tenants")
public class TenantController {
    @Autowired
    private ITenantSchemaService tenantSchemaService;

    @PostMapping("/create")
    public ResponseEntity<CommonResponse> createTenant(@RequestBody TenantRequest tenantRequest) {
        Tenant tenant = tenantSchemaService.createTenantSchema(tenantRequest);
        CommonResponse res = new CommonResponse();
        res.setStatus(HttpStatus.CREATED.value());
        res.setMessage("Tenant created successfully");
        res.setData(tenant);

        return new ResponseEntity<>(res, HttpStatus.CREATED);
    }
 @DeleteMapping("/{name}")
    public ResponseEntity<Void> deleteTenant(@PathVariable String name) {
        tenantSchemaService.dropTenantSchema(name);
        return ResponseEntity.noContent().build(); // 204 No Content on success
    }
    

}
