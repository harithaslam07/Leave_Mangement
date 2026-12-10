package com.project.LeaveManagement.DTO;

import com.project.LeaveManagement.Model.LeaveRequest;
import com.project.LeaveManagement.Model.LeaveStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record LeaveRequestResponse(
        Long id,
        Long employeeId,
        String employeeName,
        String leaveType,
        LocalDate fromDate,
        LocalDate toDate,
        int totalDays,
        String reason,
        LeaveStatus status,
        LocalDateTime appliedOn,
        String reviewedBy,
        String managerComment
) {
    public static LeaveRequestResponse from(LeaveRequest r) {
        return new LeaveRequestResponse(
                r.getId(),
                r.getEmployee().getId(),
                r.getEmployee().getName(),
                r.getLeaveType().getName(),
                r.getFromDate(),
                r.getToDate(),
                r.getTotalDays(),
                r.getReason(),
                r.getStatus(),
                r.getAppliedOn(),
                r.getReviewedBy() != null ? r.getReviewedBy().getName() : null,
                r.getManagerComment());
    }
}