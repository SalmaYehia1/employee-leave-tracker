package com.example.employeeleavetracker.repository;

import com.example.employeeleavetracker.entity.Holiday;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HolidayRepository extends JpaRepository<Holiday, Integer> {
}
