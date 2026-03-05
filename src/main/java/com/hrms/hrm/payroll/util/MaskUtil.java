package com.hrms.hrm.payroll.util;

public class MaskUtil {

    public static String maskAccountNumber(String accountNumber) {

        if (accountNumber == null || accountNumber.length() <= 4) {
            return accountNumber;
        }

        int visibleDigits = 4;
        int maskedLength = accountNumber.length() - visibleDigits;

        String maskedPart = "X".repeat(maskedLength);
        String visiblePart = accountNumber.substring(maskedLength);

        return maskedPart + visiblePart;
    }
}