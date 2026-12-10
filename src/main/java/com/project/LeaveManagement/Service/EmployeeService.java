package com.project.LeaveManagement.Service;

import com.project.LeaveManagement.DTO.EmployeeRequest;
import com.project.LeaveManagement.Exceptions.ConflictException;
import com.project.LeaveManagement.Exceptions.ResourceNotFoundException;
import com.project.LeaveManagement.Model.Employee;
import com.project.LeaveManagement.Repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final LeaveBalanceService leaveBalanceService;

    @Transactional
    public Employee addEmployee(EmployeeRequest req) {
        if (employeeRepository.existsByEmail(req.email())) {
            throw new ConflictException("Email already exists");
        }

        Employee employee = new Employee();
        employee.setName(req.name());
        employee.setEmail(req.email());
        employee.setRole(req.role());
        employee.setDepartment(req.department());

        if (req.managerId() != null) {
            Employee manager = employeeRepository.findById(req.managerId())
                    .orElseThrow(() -> new ResourceNotFoundException("Manager not found"));
            employee.setManager(manager);
        }

        Employee saved = employeeRepository.save(employee);

        // automatic leave wallet for this year
        leaveBalanceService.assignAllTypesToEmployee(saved, LocalDate.now().getYear());

        return saved;
    }

    public List<Employee> getAllEmployees() {
        return employeeRepository.findAll();
    }

    public Employee getEmployeeById(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found"));
    }

    public List<Employee> getTeam(Long managerId) {
        return employeeRepository.findByManagerId(managerId);
    }
}