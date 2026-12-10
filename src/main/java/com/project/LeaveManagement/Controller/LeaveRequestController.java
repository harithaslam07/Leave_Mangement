package com.project.LeaveManagement.Controller;

import com.project.LeaveManagement.DTO.LeaveApplyRequest;
import com.project.LeaveManagement.DTO.LeaveRequestResponse;
import com.project.LeaveManagement.DTO.LeaveReviewRequest;
import com.project.LeaveManagement.Model.LeaveRequest;
import com.project.LeaveManagement.Service.LeaveRequestService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Leave Requests", description = "Apply, approve, reject and cancel leave")
@RestController
@RequestMapping("/api/leaves")
@RequiredArgsConstructor
public class LeaveRequestController {

    private final LeaveRequestService leaveRequestService;

    @Operation(summary = "Apply for leave",
            description = "Checks dates, balance and overlap. Saves the request as PENDING.")
    @PostMapping("/apply")
    public ResponseEntity<LeaveRequestResponse> apply(@Valid @RequestBody LeaveApplyRequest request) {
        LeaveRequestResponse body = LeaveRequestResponse.from(leaveRequestService.applyLeave(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(body);
    }

    @Operation(summary = "Leave history of an employee")
    @GetMapping("/employee/{employeeId}")
    public List<LeaveRequestResponse> myLeaves(@PathVariable Long employeeId) {
        return toResponses(leaveRequestService.getMyLeaves(employeeId));
    }

    @Operation(summary = "Approve a pending leave",
            description = "Only the reporting manager (or HR if the employee has no manager). Deducts the balance.")
    @PutMapping("/{id}/approve")
    public LeaveRequestResponse approve(@PathVariable Long id,
                                        @Valid @RequestBody LeaveReviewRequest review) {
        return LeaveRequestResponse.from(leaveRequestService.approve(id, review));
    }

    @Operation(summary = "Reject a pending leave",
            description = "Same approver rules as approve. A comment is required. Balance is not changed.")
    @PutMapping("/{id}/reject")
    public LeaveRequestResponse reject(@PathVariable Long id,
                                       @Valid @RequestBody LeaveReviewRequest review) {
        return LeaveRequestResponse.from(leaveRequestService.reject(id, review));
    }

    @Operation(summary = "Cancel own pending leave",
            description = "Only the employee who applied can cancel, and only while the status is PENDING.")
    @PutMapping("/{id}/cancel")
    public LeaveRequestResponse cancel(@PathVariable Long id,
                                       @RequestParam Long employeeId) {
        return LeaveRequestResponse.from(leaveRequestService.cancel(id, employeeId));
    }

    @Operation(summary = "Pending requests of a manager's team")
    @GetMapping("/pending/manager/{managerId}")
    public List<LeaveRequestResponse> pendingForManager(@PathVariable Long managerId) {
        return toResponses(leaveRequestService.getPendingForManager(managerId));
    }

    @Operation(summary = "Pending requests that HR must review",
            description = "Requests from employees who have no manager.")
    @GetMapping("/pending/hr")
    public List<LeaveRequestResponse> pendingForHr() {
        return toResponses(leaveRequestService.getPendingForHr());
    }

    private List<LeaveRequestResponse> toResponses(List<LeaveRequest> list) {
        return list.stream().map(LeaveRequestResponse::from).toList();
    }
}