package com.project.LeaveManagement.Controller;

import com.project.LeaveManagement.DTO.LeaveBalanceResponse;
import com.project.LeaveManagement.Service.LeaveBalanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/balances")
@RequiredArgsConstructor
public class LeaveBalanceController {

    private final LeaveBalanceService leaveBalanceService;

    @PostMapping("/assign")
    public ResponseEntity<LeaveBalanceResponse> assign(@RequestParam Long employeeId,
                                                       @RequestParam Long leaveTypeId,
                                                       @RequestParam int year) {
        LeaveBalanceResponse body = LeaveBalanceResponse.from(
                leaveBalanceService.assignBalance(employeeId, leaveTypeId, year));
        return ResponseEntity.status(HttpStatus.CREATED).body(body);
    }

    @GetMapping("/employee/{employeeId}")
    public List<LeaveBalanceResponse> getBalances(@PathVariable Long employeeId,
                                                  @RequestParam int year) {
        return leaveBalanceService.getBalances(employeeId, year).stream()
                .map(LeaveBalanceResponse::from)
                .toList();
    }
}