package com.project.LeaveManagement.Controller;

import com.project.LeaveManagement.Model.LeaveType;
import com.project.LeaveManagement.Service.LeaveTypeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/leave-types")
@RequiredArgsConstructor
public class LeaveTypeController {

    private final LeaveTypeService leaveTypeService;

    @PostMapping
    public ResponseEntity<LeaveType> add(@Valid @RequestBody LeaveType leaveType) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(leaveTypeService.addLeaveType(leaveType));
    }

    @GetMapping
    public List<LeaveType> getAll() {
        return leaveTypeService.getAllLeaveTypes();
    }
}