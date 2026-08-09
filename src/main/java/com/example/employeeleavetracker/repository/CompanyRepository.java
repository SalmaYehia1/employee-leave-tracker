package com.example.employeeleavetracker.repository;

import com.example.employeeleavetracker.entity.Company;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CompanyRepository extends JpaRepository<Company, Integer> {
}
