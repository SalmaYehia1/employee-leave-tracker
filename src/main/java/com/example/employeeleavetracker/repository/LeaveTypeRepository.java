package com.example.employeeleavetracker.repository;

import com.example.employeeleavetracker.entity.LeaveType;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LeaveTypeRepository extends JpaRepository<LeaveType, Integer> {
}
