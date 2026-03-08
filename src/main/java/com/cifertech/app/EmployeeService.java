package com.cifertech.app;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import java.util.List;

@ApplicationScoped
public class EmployeeService {

    @Transactional
    public Employee createEmployee(EmployeeRequest request) {
        Employee employee = new Employee();
        employee.nombre = request.getNombre();
        employee.apellido = request.getApellido();
        employee.edad = request.getEdad() != null ? request.getEdad() : 0;
        employee.persist();
        return employee;
    }

    public List<Employee> listEmployees() {
        return Employee.listAll();
    }
}
