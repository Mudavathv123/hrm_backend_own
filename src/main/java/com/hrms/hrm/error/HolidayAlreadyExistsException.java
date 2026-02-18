package com.hrms.hrm.error;

public class HolidayAlreadyExistsException extends RuntimeException {
    public HolidayAlreadyExistsException(String message) {
        super(message);
    }
}
