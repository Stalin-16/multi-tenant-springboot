package com.task.multitenant.dto.request;

public class TenantRequest {
    private String name;
    private String schemaName;

    public String getName() {
        return name;
    }    

    public void setName(String name) {
        this.name = name;
    }

    public String getSchemaName() {
        return schemaName;
    }

    public void setSchemaName(String schemaName) {
        this.schemaName = schemaName;
    }

    

}
