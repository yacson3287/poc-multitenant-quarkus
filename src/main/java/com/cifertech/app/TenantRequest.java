package com.cifertech.app;

public class TenantRequest {

    private String tenantName;

    public TenantRequest() {
    }

    public TenantRequest(String tenantName) {
        this.tenantName = tenantName;
    }

    public String getTenantName() {
        return tenantName;
    }

    public void setTenantName(String tenantName) {
        this.tenantName = tenantName;
    }
}
