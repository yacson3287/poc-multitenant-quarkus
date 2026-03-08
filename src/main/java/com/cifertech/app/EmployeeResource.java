package com.cifertech.app;

import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;
import java.util.Map;

@Path("/employees")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class EmployeeResource {

    @Inject
    EmployeeService employeeService;

    @POST
    public Response createEmployee(@HeaderParam("x-tenant") String tenant, EmployeeRequest request) {
        if (tenant == null || tenant.isBlank()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("error", "x-tenant header is required"))
                    .build();
        }

        if (request.getNombre() == null || request.getApellido() == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("error", "nombre and apellido are required"))
                    .build();
        }

        Employee employee = employeeService.createEmployee(request);

        return Response.status(Response.Status.CREATED)
                .entity(Map.of(
                        "id", employee.id,
                        "nombre", employee.nombre,
                        "apellido", employee.apellido
                ))
                .build();
    }

    @GET
    public Response listEmployees(@HeaderParam("x-tenant") String tenant) {
        if (tenant == null || tenant.isBlank()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("error", "x-tenant header is required"))
                    .build();
        }

        List<Employee> employees = employeeService.listEmployees();

        return Response.ok(employees).build();
    }
}
