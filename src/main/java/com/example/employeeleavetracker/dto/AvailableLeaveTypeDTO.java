package com.example.employeeleavetracker.dto;

public class AvailableLeaveTypeDTO {
    private Integer leaveTypeId;
    private String leaveTypeName;
    private Integer maxDays;
    private Integer remainingDays;

    public AvailableLeaveTypeDTO(Integer leaveTypeId, String leaveTypeName, Integer maxDays, Integer remainingDays) {
        this.leaveTypeId = leaveTypeId;
        this.leaveTypeName = leaveTypeName;
        this.maxDays = maxDays;
        this.remainingDays = remainingDays;
    }

    public Integer getLeaveTypeId() { return leaveTypeId; }
    public String getLeaveTypeName() { return leaveTypeName; }
    public Integer getMaxDays() { return maxDays; }
    public Integer getRemainingDays() { return remainingDays; }
}