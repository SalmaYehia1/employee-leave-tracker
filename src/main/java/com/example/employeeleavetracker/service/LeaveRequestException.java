package com.example.employeeleavetracker.service;

public class LeaveRequestException extends RuntimeException {
    public LeaveRequestException(String message) {
        super(message);
    }
}