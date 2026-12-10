package com.project.LeaveManagement.Service;

import com.project.LeaveManagement.Exceptions.ConflictException;
import com.project.LeaveManagement.Model.LeaveType;
import com.project.LeaveManagement.Repository.LeaveTypeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LeaveTypeService {

    private final LeaveTypeRepository leaveTypeRepository;
    private final LeaveBalanceService leaveBalanceService;

    @Transactional
    public LeaveType addLeaveType(LeaveType leaveType) {
        leaveType.setName(leaveType.getName().trim().toUpperCase());

        if (leaveTypeRepository.existsByName(leaveType.getName())) {
            throw new ConflictException("Leave type already exists");
        }

        LeaveType saved = leaveTypeRepository.save(leaveType);

        // everyone already in the company gets this new type
        leaveBalanceService.assignTypeToAllEmployees(saved, LocalDate.now().getYear());

        return saved;
    }

    public List<LeaveType> getAllLeaveTypes() {
        return leaveTypeRepository.findAll();
    }
}