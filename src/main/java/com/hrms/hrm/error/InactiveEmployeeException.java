package com.hrms.hrm.error;

public class InactiveEmployeeException extends RuntimeException {
    public InactiveEmployeeException(String message) {
        super(message);
    }
}
