package com.cifertech.app;

import io.agroal.api.AgroalDataSource;
import io.quarkus.agroal.DataSource;
import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.enterprise.inject.Any;
import jakarta.enterprise.inject.Instance;
import jakarta.inject.Inject;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.flywaydb.core.Flyway;
import org.jboss.logging.Logger;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class TenantService {
    
    private static final Logger LOG = Logger.getLogger(TenantService.class);

    @Inject
    @Any
    Instance<AgroalDataSource> dataSources;

    @ConfigProperty(name = "app.tenant.databases", defaultValue = "xenia_db1")
    List<String> tenantDatabases;

    /**
     * Listener that automatically runs migrations on all existing tenant schemas
     * across all configured databases when the Quarkus application starts up.
     */
    void onStart(@Observes StartupEvent ev) {
        migrateAllTenantsInAllDatabases();
    }

    public void migrateAllTenantsInAllDatabases() {
        for (String dbName : tenantDatabases) {
            LOG.info("Checking schemas for database: " + dbName);
            try {
                AgroalDataSource dataSource = getDataSource(dbName);
                List<String> schemas = getAllTenantSchemas(dataSource);
                for (String schema : schemas) {
                    LOG.info("Running migrations for schema: " + schema + " in db: " + dbName);
                    runMigrations(dataSource, schema);
                }
            } catch (Exception e) {
                LOG.error("Failed to migrate tenants for db: " + dbName, e);
            }
        }
    }

    private AgroalDataSource getDataSource(String dbName) {
        Instance<AgroalDataSource> dsInstance = dataSources.select(new DataSource.DataSourceLiteral(dbName));
        if (dsInstance.isUnsatisfied()) {
             throw new IllegalArgumentException("No datasource configured for: " + dbName);
        }
        return dsInstance.get();
    }

    private List<String> getAllTenantSchemas(AgroalDataSource dataSource) {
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
     * 1. Creating a PostgreSQL schema for the tenant in the specified DB
     * 2. Running all Flyway migrations within that schema
     */
    public void createTenant(String dbName, String tenantName) {
        String schemaName = sanitizeSchemaName(tenantName);
        AgroalDataSource dataSource = getDataSource(dbName);
        createSchema(dataSource, schemaName);
        runMigrations(dataSource, schemaName);
    }

    private void createSchema(AgroalDataSource dataSource, String schemaName) {
        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement()) {
            statement.execute("CREATE SCHEMA IF NOT EXISTS \"" + schemaName + "\"");
        } catch (SQLException e) {
            throw new RuntimeException("Error creating schema: " + schemaName, e);
        }
    }

    private void runMigrations(AgroalDataSource dataSource, String schemaName) {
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
