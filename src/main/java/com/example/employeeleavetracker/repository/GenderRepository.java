package com.example.employeeleavetracker.repository;

import com.example.employeeleavetracker.entity.Gender;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GenderRepository extends JpaRepository<Gender, Integer> {
}
