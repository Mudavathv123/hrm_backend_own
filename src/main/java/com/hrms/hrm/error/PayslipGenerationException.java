package com.hrms.hrm.error;

public class PayslipGenerationException extends RuntimeException {
    public PayslipGenerationException(String message) {
        super(message);
    }
    
    public PayslipGenerationException(String message, Throwable cause) {
        super(message, cause);
    }
}
