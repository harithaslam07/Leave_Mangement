package com.project.LeaveManagement.Controller;

import com.project.LeaveManagement.DTO.EmployeeRequest;
import com.project.LeaveManagement.DTO.EmployeeResponse;
import com.project.LeaveManagement.Service.EmployeeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/employees")
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeService employeeService;

    @PostMapping
    public ResponseEntity<EmployeeResponse> addEmployee(@Valid @RequestBody EmployeeRequest request) {
        EmployeeResponse body = EmployeeResponse.from(employeeService.addEmployee(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(body);
    }

    @GetMapping
    public List<EmployeeResponse> getAll() {
        return employeeService.getAllEmployees().stream()
                .map(EmployeeResponse::from)
                .toList();
    }

    @GetMapping("/{id}")
    public EmployeeResponse getById(@PathVariable Long id) {
        return EmployeeResponse.from(employeeService.getEmployeeById(id));
    }

    @GetMapping("/manager/{managerId}")
    public List<EmployeeResponse> getTeam(@PathVariable Long managerId) {
        return employeeService.getTeam(managerId).stream()
                .map(EmployeeResponse::from)
                .toList();
    }
}