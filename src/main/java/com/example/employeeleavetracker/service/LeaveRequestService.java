package com.example.employeeleavetracker.service;

import com.example.employeeleavetracker.dto.AvailableLeaveTypeDTO;
import com.example.employeeleavetracker.entity.*;
import com.example.employeeleavetracker.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.Year;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class LeaveRequestService {

    private final EmployeeRepository employeeRepository;
    private final LeaveTypeRepository leaveTypeRepository;
    private final LeaveBalanceRepository leaveBalanceRepository;
    private final LeaveRequestRepository leaveRequestRepository;
    private final WorkingDaysRepository workingDaysRepository;

    public LeaveRequestService(EmployeeRepository employeeRepository,
                               LeaveTypeRepository leaveTypeRepository,
                               LeaveBalanceRepository leaveBalanceRepository,
                               LeaveRequestRepository leaveRequestRepository,
                               WorkingDaysRepository workingDaysRepository) {
        this.employeeRepository = employeeRepository;
        this.leaveTypeRepository = leaveTypeRepository;
        this.leaveBalanceRepository = leaveBalanceRepository;
        this.leaveRequestRepository = leaveRequestRepository;
        this.workingDaysRepository = workingDaysRepository;
    }

    // ---------- eligibility check, reused by both methods below ----------
    private boolean isEligible(Employee employee, LeaveType leaveType) {
        if (leaveType.getGenderRestriction() != null
                && !leaveType.getGenderRestriction().getId().equals(employee.getGender().getId())) {
            return false;
        }
        String typeName = leaveType.getName().toLowerCase();
        if (typeName.contains("maternity")) {
            if (employee.getMaritalStatus() == null
                    || !"Married".equalsIgnoreCase(employee.getMaritalStatus().getName())) {
                return false;
            }
        }
        if (typeName.contains("military") && employee.getMilitaryStatus() == null) {
            return false;
        }
        return true;
    }

    // ---------- for the UI: which leave types to show, with remaining days ----------
    public List<AvailableLeaveTypeDTO> getAvailableLeaveTypes(Integer employeeId, int year) {
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new LeaveRequestException("Employee not found: " + employeeId));

        return leaveTypeRepository.findAll().stream()
                .filter(lt -> isEligible(employee, lt))
                .map(lt -> {
                    Integer remaining = leaveBalanceRepository
                            .findByEmployee_IdAndLeaveType_IdAndYear(employeeId, lt.getId(), year)
                            .map(LeaveBalance::getTotalDays)
                            .orElse(0);
                    return new AvailableLeaveTypeDTO(lt.getId(), lt.getName(), lt.getMaxDays(), remaining);
                })
                .collect(Collectors.toList());
    }

    // ---------- submit ----------
    @Transactional
    public LeaveRequest submitRequest(Integer employeeId, Integer leaveTypeId,
                                      LocalDate startDate, LocalDate endDate) {

        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new LeaveRequestException("Employee not found: " + employeeId));

        LeaveType leaveType = leaveTypeRepository.findById(leaveTypeId)
                .orElseThrow(() -> new LeaveRequestException("Leave type not found: " + leaveTypeId));

        if (endDate.isBefore(startDate)) {
            throw new LeaveRequestException("End date cannot be before start date");
        }

        if (!isEligible(employee, leaveType)) {
            throw new LeaveRequestException(
                    "'" + leaveType.getName() + "' is not available for " + employee.getName());
        }

        // working days = calendar days MINUS that company's weekends AND holidays
        // (this is the part that was missing before — was using raw calendar days)
        Integer workingDays = workingDaysRepository.calculateWorkingDays(
                employee.getCompany().getId(), startDate, endDate);

        int year = startDate.getYear();
        LeaveBalance balance = leaveBalanceRepository
                .findByEmployee_IdAndLeaveType_IdAndYear(employeeId, leaveTypeId, year)
                .orElseThrow(() -> new LeaveRequestException(
                        "No leave balance record found for this employee/type/year"));

        if (workingDays > balance.getTotalDays()) {
            throw new LeaveRequestException(
                    "Requested " + workingDays + " working day(s), but only " +
                            balance.getTotalDays() + " remaining for '" + leaveType.getName() + "'"
            );
        }

        LeaveRequest request = new LeaveRequest();
        request.setEmployee(employee);
        request.setLeaveType(leaveType);
        request.setStartDate(startDate);
        request.setEndDate(endDate);
        leaveRequestRepository.save(request);

        balance.setTotalDays(balance.getTotalDays() - workingDays);
        leaveBalanceRepository.save(balance);

        return request;
    }
}