package com.cifertech.app;

import io.agroal.api.AgroalDataSource;
import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;
import org.flywaydb.core.Flyway;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class TenantService {

    @Inject
    AgroalDataSource dataSource;

    /**
     * Listener that automatically runs migrations on all existing tenant schemas
     * when the Quarkus application starts up.
     */
    void onStart(@Observes StartupEvent ev) {
        migrateAllTenants();
    }

    public void migrateAllTenants() {
        List<String> schemas = getAllTenantSchemas();
        for (String schema : schemas) {
            runMigrations(schema);
        }
    }

    private List<String> getAllTenantSchemas() {
        List<String> schemas = new ArrayList<>();
        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement();
             ResultSet rs = statement.executeQuery("SELECT schema_name FROM information_schema.schemata WHERE schema_name LIKE 'tenant_%'")) {
            while (rs.next()) {
                schemas.add(rs.getString("schema_name"));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error fetching tenant schemas", e);
        }
        return schemas;
    }

    /**
     * Creates a new tenant by:
     * 1. Creating a PostgreSQL schema for the tenant
     * 2. Running all Flyway migrations within that schema
     */
    public void createTenant(String tenantName) {
        String schemaName = sanitizeSchemaName(tenantName);
        createSchema(schemaName);
        runMigrations(schemaName);
    }

    private void createSchema(String schemaName) {
        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement()) {
            statement.execute("CREATE SCHEMA IF NOT EXISTS \"" + schemaName + "\"");
        } catch (SQLException e) {
            throw new RuntimeException("Error creating schema: " + schemaName, e);
        }
    }

    private void runMigrations(String schemaName) {
        Flyway flyway = Flyway.configure()
                .dataSource(dataSource)
                .schemas(schemaName)
                .locations("classpath:db/migration")
                .load();
        flyway.migrate();
    }

    /**
     * Sanitizes the tenant name to be used as a PostgreSQL schema name.
     * Removes any characters that are not alphanumeric or underscores,
     * and converts to lowercase.
     */
    private String sanitizeSchemaName(String tenantName) {
        return tenantName.toLowerCase().replaceAll("[^a-z0-9_]", "_");
    }
}
