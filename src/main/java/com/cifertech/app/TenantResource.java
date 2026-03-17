package com.cifertech.app;

import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.HeaderParam;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.Map;

@Path("/tenants")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class TenantResource {

    @Inject
    TenantService tenantService;

    @POST
    public Response createTenant(@HeaderParam("x-db") String dbName, TenantRequest request) {
        if (request.getTenantName() == null || request.getTenantName().isBlank()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("error", "tenantName is required"))
                    .build();
        }

        if (dbName == null || dbName.isBlank()) {
            dbName = "xenia_db1";
        }

        tenantService.createTenant(dbName, request.getTenantName());

        return Response.status(Response.Status.CREATED)
                .entity(Map.of(
                        "message", "Tenant created successfully",
                        "db", dbName,
                        "tenant", request.getTenantName()
                ))
                .build();
    }
}
