package com.project.LeaveManagement.Repository;

import com.project.LeaveManagement.Model.LeaveType;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LeaveTypeRepository extends JpaRepository<LeaveType, Long> {

    boolean existsByName(String name);
}