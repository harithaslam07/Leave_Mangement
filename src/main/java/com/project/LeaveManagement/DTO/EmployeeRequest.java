package com.project.LeaveManagement.DTO;

import com.project.LeaveManagement.Model.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record EmployeeRequest(
        @NotBlank(message = "Name is required") String name,
        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email") String email,
        @NotNull(message = "Role is required") Role role,
        String department,
        Long managerId
) {}