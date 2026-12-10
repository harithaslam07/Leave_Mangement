package com.project.LeaveManagement.DTO;

import jakarta.validation.constraints.NotNull;

public record LeaveReviewRequest(
        @NotNull(message = "Approver id is required") Long approverId,
        String comment
) {}