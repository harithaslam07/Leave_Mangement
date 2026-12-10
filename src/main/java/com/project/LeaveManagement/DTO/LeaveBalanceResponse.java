package com.project.LeaveManagement.DTO;

import com.project.LeaveManagement.Model.LeaveBalance;

public record LeaveBalanceResponse(
        Long id,
        Long employeeId,
        String employeeName,
        String leaveType,
        int year,
        int totalDays,
        int usedDays,
        int remainingDays
) {
    public static LeaveBalanceResponse from(LeaveBalance b) {
        return new LeaveBalanceResponse(
                b.getId(),
                b.getEmployee().getId(),
                b.getEmployee().getName(),
                b.getLeaveType().getName(),
                b.getYear(),
                b.getTotalDays(),
                b.getUsedDays(),
                b.getRemainingDays());
    }
}