package com.example.employeeleavetracker.repository;

import com.example.employeeleavetracker.entity.LeaveBalance;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LeaveBalanceRepository extends JpaRepository<LeaveBalance, Integer> {
    Optional<LeaveBalance> findByEmployee_IdAndLeaveType_IdAndYear(
            Integer employeeId, Integer leaveTypeId, Integer year);

    //added
}