package com.project.LeaveManagement.DTO;

import com.project.LeaveManagement.Model.Employee;
import com.project.LeaveManagement.Model.Role;

public record EmployeeResponse(
        Long id,
        String name,
        String email,
        Role role,
        String department,
        Long managerId,
        String managerName
) {
    public static EmployeeResponse from(Employee e) {
        Employee m = e.getManager();
        return new EmployeeResponse(
                e.getId(),
                e.getName(),
                e.getEmail(),
                e.getRole(),
                e.getDepartment(),
                m != null ? m.getId() : null,
                m != null ? m.getName() : null);
    }
}