package com.example.employeeleavetracker.repository;

import com.example.employeeleavetracker.entity.MaritalStatus;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MaritalStatusRepository extends JpaRepository<MaritalStatus, Integer> {
}
