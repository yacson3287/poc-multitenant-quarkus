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
        return "xenia_db1|public";
    }

    @Override
    public String resolveTenantId() {
        String dbName = context.request().getHeader("x-db");
        if (dbName == null || dbName.isBlank()) {
            dbName = "xenia_db1"; // Or any fallback logic
        } else {
            dbName = dbName.toLowerCase().replaceAll("[^a-z0-9_]", "_");
        }

        String tenant = context.request().getHeader("x-tenant");
        if (tenant == null || tenant.isBlank()) {
            tenant = "public";
        } else {
            tenant = tenant.toLowerCase().replaceAll("[^a-z0-9_]", "_");
        }

        return dbName + "|" + tenant;
    }
}
