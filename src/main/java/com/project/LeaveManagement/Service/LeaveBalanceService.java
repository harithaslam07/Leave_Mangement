package com.project.LeaveManagement.Service;

import com.project.LeaveManagement.Exceptions.ConflictException;
import com.project.LeaveManagement.Exceptions.ResourceNotFoundException;
import com.project.LeaveManagement.Model.Employee;
import com.project.LeaveManagement.Model.LeaveBalance;
import com.project.LeaveManagement.Model.LeaveType;
import com.project.LeaveManagement.Repository.EmployeeRepository;
import com.project.LeaveManagement.Repository.LeaveBalanceRepository;
import com.project.LeaveManagement.Repository.LeaveTypeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LeaveBalanceService {

    private final LeaveBalanceRepository leaveBalanceRepository;
    private final EmployeeRepository employeeRepository;
    private final LeaveTypeRepository leaveTypeRepository;

    // ---------- manual assign (API 7) ----------

    public LeaveBalance assignBalance(Long employeeId, Long leaveTypeId, int year) {

        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found"));

        LeaveType leaveType = leaveTypeRepository.findById(leaveTypeId)
                .orElseThrow(() -> new ResourceNotFoundException("Leave type not found"));

        boolean exists = leaveBalanceRepository
                .findByEmployeeIdAndLeaveTypeIdAndYear(employeeId, leaveTypeId, year)
                .isPresent();

        if (exists) {
            throw new ConflictException("Balance already assigned for this year");
        }

        return createBalance(employee, leaveType, year);
    }

    public List<LeaveBalance> getBalances(Long employeeId, int year) {
        return leaveBalanceRepository.findByEmployeeIdAndYear(employeeId, year);
    }

    // ---------- automatic assign ----------

    // A new employee joined: give one balance for every leave type
    @Transactional
    public void assignAllTypesToEmployee(Employee employee, int year) {
        for (LeaveType type : leaveTypeRepository.findAll()) {
            createIfMissing(employee, type, year);
        }
    }

    // A new leave type was created: give it to every employee
    @Transactional
    public void assignTypeToAllEmployees(LeaveType type, int year) {
        for (Employee employee : employeeRepository.findAll()) {
            createIfMissing(employee, type, year);
        }
    }

    // New year: everyone gets every type (used by the optional scheduler below)
    @Transactional
    public void assignYearForEveryone(int year) {
        List<LeaveType> types = leaveTypeRepository.findAll();
        for (Employee employee : employeeRepository.findAll()) {
            for (LeaveType type : types) {
                createIfMissing(employee, type, year);
            }
        }
    }

    // ---------- helpers ----------

    private void createIfMissing(Employee employee, LeaveType type, int year) {
        boolean exists = leaveBalanceRepository
                .findByEmployeeIdAndLeaveTypeIdAndYear(employee.getId(), type.getId(), year)
                .isPresent();

        if (!exists) {
            createBalance(employee, type, year);
        }
    }

    private LeaveBalance createBalance(Employee employee, LeaveType type, int year) {
        LeaveBalance balance = new LeaveBalance();
        balance.setEmployee(employee);
        balance.setLeaveType(type);
        balance.setYear(year);
        balance.setTotalDays(type.getYearlyDays());
        balance.setUsedDays(0);
        return leaveBalanceRepository.save(balance);
    }
}