package com.example.employeeleavetracker.repository;

import com.example.employeeleavetracker.entity.MilitaryStatus;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MilitaryStatusRepository extends JpaRepository<MilitaryStatus, Integer> {
}
