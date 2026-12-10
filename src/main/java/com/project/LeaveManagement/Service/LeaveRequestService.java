package com.project.LeaveManagement.Service;

import com.project.LeaveManagement.DTO.LeaveApplyRequest;
import com.project.LeaveManagement.DTO.LeaveReviewRequest;
import com.project.LeaveManagement.Exceptions.BadRequestException;
import com.project.LeaveManagement.Exceptions.ConflictException;
import com.project.LeaveManagement.Exceptions.ForbiddenActionException;
import com.project.LeaveManagement.Exceptions.ResourceNotFoundException;
import com.project.LeaveManagement.Model.*;
import com.project.LeaveManagement.Repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LeaveRequestService {

    private final LeaveRequestRepository leaveRequestRepository;
    private final LeaveBalanceRepository leaveBalanceRepository;
    private final EmployeeRepository employeeRepository;
    private final LeaveTypeRepository leaveTypeRepository;

    // ---------------- APPLY ----------------

    @Transactional
    public LeaveRequest applyLeave(LeaveApplyRequest req) {

        Employee employee = employeeRepository.findById(req.employeeId())
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found"));

        LeaveType leaveType = leaveTypeRepository.findById(req.leaveTypeId())
                .orElseThrow(() -> new ResourceNotFoundException("Leave type not found"));

        LocalDate from = req.fromDate();
        LocalDate to = req.toDate();

        // 1. Date checks
        if (to.isBefore(from)) {
            throw new BadRequestException("To date cannot be before from date");
        }
        if (from.isBefore(LocalDate.now())) {
            throw new BadRequestException("Cannot apply for past dates");
        }
        if (from.getYear() != to.getYear()) {
            throw new BadRequestException("Leave cannot span two years. Apply separately");
        }

        // 2. Count days (both dates included)
        int days = (int) ChronoUnit.DAYS.between(from, to) + 1;

        // 3. Balance check
        LeaveBalance balance = leaveBalanceRepository
                .findByEmployeeIdAndLeaveTypeIdAndYear(employee.getId(), leaveType.getId(), from.getYear())
                .orElseThrow(() -> new ResourceNotFoundException("No leave balance assigned for this year"));

        if (days > balance.getRemainingDays()) {
            throw new BadRequestException("Not enough leave balance. Remaining: "
                    + balance.getRemainingDays());
        }

        // 4. Overlap check
        long clashes = leaveRequestRepository.countOverlapping(
                employee.getId(),
                List.of(LeaveStatus.PENDING, LeaveStatus.APPROVED),
                from, to);

        if (clashes > 0) {
            throw new ConflictException("You already have leave in these dates");
        }

        // 5. Save as PENDING
        LeaveRequest request = new LeaveRequest();
        request.setEmployee(employee);
        request.setLeaveType(leaveType);
        request.setFromDate(from);
        request.setToDate(to);
        request.setTotalDays(days);
        request.setReason(req.reason());
        request.setStatus(LeaveStatus.PENDING);

        return leaveRequestRepository.save(request);
    }

    public List<LeaveRequest> getMyLeaves(Long employeeId) {
        return leaveRequestRepository.findByEmployeeId(employeeId);
    }

    // ---------------- APPROVE / REJECT / CANCEL ----------------

    @Transactional
    public LeaveRequest approve(Long requestId, LeaveReviewRequest review) {

        LeaveRequest request = getPendingRequest(requestId);
        Employee approver = checkApprover(request, review.approverId());

        LeaveBalance balance = leaveBalanceRepository
                .findByEmployeeIdAndLeaveTypeIdAndYear(
                        request.getEmployee().getId(),
                        request.getLeaveType().getId(),
                        request.getFromDate().getYear())
                .orElseThrow(() -> new ResourceNotFoundException("No leave balance found"));

        if (request.getTotalDays() > balance.getRemainingDays()) {
            throw new ConflictException("Not enough balance to approve. Remaining: "
                    + balance.getRemainingDays());
        }

        balance.setUsedDays(balance.getUsedDays() + request.getTotalDays());
        leaveBalanceRepository.save(balance);

        request.setStatus(LeaveStatus.APPROVED);
        request.setReviewedBy(approver);
        request.setManagerComment(review.comment());
        return leaveRequestRepository.save(request);
    }

    @Transactional
    public LeaveRequest reject(Long requestId, LeaveReviewRequest review) {

        LeaveRequest request = getPendingRequest(requestId);
        Employee approver = checkApprover(request, review.approverId());

        if (review.comment() == null || review.comment().isBlank()) {
            throw new BadRequestException("Comment is required when rejecting");
        }

        request.setStatus(LeaveStatus.REJECTED);
        request.setReviewedBy(approver);
        request.setManagerComment(review.comment());
        return leaveRequestRepository.save(request);
    }

    @Transactional
    public LeaveRequest cancel(Long requestId, Long employeeId) {

        LeaveRequest request = getPendingRequest(requestId);

        if (!request.getEmployee().getId().equals(employeeId)) {
            throw new ForbiddenActionException("You can cancel only your own leave");
        }

        request.setStatus(LeaveStatus.CANCELLED);
        return leaveRequestRepository.save(request);
    }

    // ---------------- PENDING LISTS ----------------

    public List<LeaveRequest> getPendingForManager(Long managerId) {
        return leaveRequestRepository
                .findByEmployeeManagerIdAndStatus(managerId, LeaveStatus.PENDING);
    }

    public List<LeaveRequest> getPendingForHr() {
        return leaveRequestRepository
                .findByEmployeeManagerIsNullAndStatus(LeaveStatus.PENDING);
    }

    // ---------------- HELPERS ----------------

    private LeaveRequest getPendingRequest(Long requestId) {
        LeaveRequest request = leaveRequestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Leave request not found"));

        if (request.getStatus() != LeaveStatus.PENDING) {
            throw new ConflictException("Only pending requests can be changed. Current status: "
                    + request.getStatus());
        }
        return request;
    }

    private Employee checkApprover(LeaveRequest request, Long approverId) {
        Employee approver = employeeRepository.findById(approverId)
                .orElseThrow(() -> new ResourceNotFoundException("Approver not found"));
        Employee owner = request.getEmployee();

        if (approver.getId().equals(owner.getId())) {
            throw new ForbiddenActionException("You cannot review your own leave");
        }

        if (owner.getManager() != null) {
            if (!owner.getManager().getId().equals(approver.getId())) {
                throw new ForbiddenActionException("Only the reporting manager can review this leave");
            }
        } else if (approver.getRole() != Role.HR) {
            throw new ForbiddenActionException("Only HR can review this leave");
        }
        return approver;
    }
}