package com.task.multitenant.dto.response;

import com.task.multitenant.entity.Resource;

public class ResourceResponseDto {
    Long id;
    String name;
    String description;
    String tenantId;
    UserResponseDto owner;
    boolean isDeleted;

    public ResourceResponseDto(Long id,String name, String description, String tenantId, UserResponseDto owner, boolean isDeleted) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.tenantId = tenantId;
        this.owner = owner;
        this.isDeleted = isDeleted;
    }

     public ResourceResponseDto(Resource resource) {
        this.id = resource.getId();
        this.name = resource.getName();
        this.description = resource.getDescription();
        this.tenantId = resource.getTenantId();
        this.owner = new UserResponseDto(resource.getOwner());
        this.isDeleted = resource.isDeleted();
    }
    
    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }
    public String getDescription() {
        return description;
    }
    public void setDescription(String description) {
        this.description = description;
    }
    public String getTenantId() {
        return tenantId;
    }
    public void setTenantId(String tenantId) {
        this.tenantId = tenantId;
    }
    public UserResponseDto getOwner() {
        return owner;
    }
    public void setOwner(UserResponseDto owner) {
        this.owner = owner;
    }
    public boolean isDeleted() {
        return isDeleted;
    }
    public void setDeleted(boolean isDeleted) {
        this.isDeleted = isDeleted;
    }


    public Long getId() {
        return id;
    }


    public void setId(Long id) {
        this.id = id;
    }
    
}
