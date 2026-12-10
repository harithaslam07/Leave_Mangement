package com.project.LeaveManagement.Model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
        name = "leave_balances",
        uniqueConstraints = @UniqueConstraint(
                columnNames = {"employee_id", "leave_type_id", "leave_year"}
        )
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LeaveBalance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "employee_id")
    private Employee employee;

    @ManyToOne(optional = false)
    @JoinColumn(name = "leave_type_id")
    private LeaveType leaveType;

    @Column(name = "leave_year", nullable = false)
    private int year;

    @Column(nullable = false)
    private int totalDays;

    @Column(nullable = false)
    private int usedDays = 0;

    public int getRemainingDays() {
        return totalDays - usedDays;
    }
}