package com.example.employeeleavetracker.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

@Entity
@Table(name = "LeaveBalance")
@Getter
@Setter
public class LeaveBalance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    // ON DELETE CASCADE in SQL
    @ManyToOne(optional = false)
    @JoinColumn(name = "employee_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Employee employee;

    // ON DELETE CASCADE in SQL
    @ManyToOne(optional = false)
    @JoinColumn(name = "leave_type_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private LeaveType leaveType;

    @Column(nullable = false)
    private Integer year;

    @Column(name = "total_days", nullable = false)
    private Integer totalDays;
}
