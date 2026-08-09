package com.example.employeeleavetracker.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;

@Repository
public class WorkingDaysRepository {

    @PersistenceContext
    private EntityManager entityManager;

    public Integer calculateWorkingDays(Integer companyId, LocalDate startDate, LocalDate endDate) {
        Query query = entityManager.createNativeQuery("SELECT fn_working_days(:companyId, :startDate, :endDate)");
        query.setParameter("companyId", companyId);
        query.setParameter("startDate", startDate);
        query.setParameter("endDate", endDate);
        Object result = query.getSingleResult();
        return ((Number) result).intValue();
    }
}