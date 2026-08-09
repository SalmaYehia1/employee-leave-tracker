package com.example.employeeleavetracker.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "LeaveType")
@Getter
@Setter
public class LeaveType {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(length = 255, nullable = false)
    private String name;

    @Column(name = "max_days", nullable = false)
    private Integer maxDays;

    // nullable in SQL -> optional relationship, no cascade specified (NO ACTION)
    @ManyToOne
    @JoinColumn(name = "gender_restriction_id", nullable = true)
    private Gender genderRestriction;
}
