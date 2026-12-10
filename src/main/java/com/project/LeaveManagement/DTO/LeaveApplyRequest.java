package com.project.LeaveManagement.DTO;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record LeaveApplyRequest(
        @NotNull(message = "Employee id is required") Long employeeId,
        @NotNull(message = "Leave type id is required") Long leaveTypeId,
        @NotNull(message = "From date is required") LocalDate fromDate,
        @NotNull(message = "To date is required") LocalDate toDate,
        String reason
) {}