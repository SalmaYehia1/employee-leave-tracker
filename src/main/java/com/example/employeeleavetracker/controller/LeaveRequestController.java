package com.example.employeeleavetracker.controller;

import com.example.employeeleavetracker.dto.AvailableLeaveTypeDTO;
import com.example.employeeleavetracker.entity.LeaveRequest;
import com.example.employeeleavetracker.service.LeaveRequestException;
import com.example.employeeleavetracker.service.LeaveRequestService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.Year;
import java.util.List;

@RestController
@RequestMapping("/api/leave-requests")
public class LeaveRequestController {

    private final LeaveRequestService leaveRequestService;

    public LeaveRequestController(LeaveRequestService leaveRequestService) {
        this.leaveRequestService = leaveRequestService;
    }

    @GetMapping("/available-types/{employeeId}")
    public ResponseEntity<List<AvailableLeaveTypeDTO>> getAvailableTypes(
            @PathVariable Integer employeeId,
            @RequestParam(required = false) Integer year) {
        int y = (year != null) ? year : Year.now().getValue();
        return ResponseEntity.ok(leaveRequestService.getAvailableLeaveTypes(employeeId, y));
    }

    @PostMapping
    public ResponseEntity<?> submit(@RequestParam Integer employeeId,
                                    @RequestParam Integer leaveTypeId,
                                    @RequestParam LocalDate startDate,
                                    @RequestParam LocalDate endDate) {
        try {
            LeaveRequest request = leaveRequestService.submitRequest(employeeId, leaveTypeId, startDate, endDate);
            return ResponseEntity.ok(request);
        } catch (LeaveRequestException ex) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
        }
    }
}