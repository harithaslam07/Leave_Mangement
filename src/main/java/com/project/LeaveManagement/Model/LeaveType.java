package com.project.LeaveManagement.Model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Entity
@Table(name = "leave_types")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LeaveType {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Leave type name is required")
    @Column(nullable = false, unique = true)
    private String name;

    @Min(value = 1, message = "Yearly days must be at least 1")
    @Column(nullable = false)
    private int yearlyDays;
}