package com.cifertech.app;

import io.quarkus.hibernate.orm.PersistenceUnitExtension;
import io.quarkus.hibernate.orm.runtime.tenant.TenantResolver;
import io.vertx.ext.web.RoutingContext;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;

@PersistenceUnitExtension
@RequestScoped
public class CustomTenantResolver implements TenantResolver {

    @Inject
    RoutingContext context;

    @Override
    public String getDefaultTenantId() {
        return "public";
    }

    @Override
    public String resolveTenantId() {
        String tenant = context.request().getHeader("x-tenant");
        if (tenant == null || tenant.isBlank()) {
            return getDefaultTenantId();
        }
        return tenant.toLowerCase().replaceAll("[^a-z0-9_]", "_");
    }
}
