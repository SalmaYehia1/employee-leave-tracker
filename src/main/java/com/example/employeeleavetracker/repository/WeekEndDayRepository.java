package com.example.employeeleavetracker.repository;

import com.example.employeeleavetracker.entity.WeekEndDay;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WeekEndDayRepository extends JpaRepository<WeekEndDay, Integer> {
}
