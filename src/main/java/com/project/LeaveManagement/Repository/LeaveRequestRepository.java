package com.project.LeaveManagement.Repository;

import com.project.LeaveManagement.Model.LeaveRequest;
import com.project.LeaveManagement.Model.LeaveStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.List;

public interface LeaveRequestRepository extends JpaRepository<LeaveRequest, Long> {

    List<LeaveRequest> findByEmployeeId(Long employeeId);

    List<LeaveRequest> findByEmployeeManagerIdAndStatus(Long managerId, LeaveStatus status);
    List<LeaveRequest> findByEmployeeManagerIsNullAndStatus(LeaveStatus status);
    @Query("""
        SELECT COUNT(r) FROM LeaveRequest r
        WHERE r.employee.id = :employeeId
          AND r.status IN :statuses
          AND r.fromDate <= :toDate
          AND r.toDate >= :fromDate
        """)
    long countOverlapping(@Param("employeeId") Long employeeId,
                          @Param("statuses") List<LeaveStatus> statuses,
                          @Param("fromDate") LocalDate fromDate,
                          @Param("toDate") LocalDate toDate);}