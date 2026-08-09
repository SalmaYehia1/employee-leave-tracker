package com.example.employeeleavetracker.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

@Entity
@Table(name = "WeekEndDay")
@Getter
@Setter
public class WeekEndDay {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    // ON DELETE CASCADE in SQL
    @ManyToOne(optional = false)
    @JoinColumn(name = "company_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Company company;

    // TINYINT in SQL -> Byte in Java
    @Column(name = "day_index", nullable = false)
    private Byte dayIndex;
}
