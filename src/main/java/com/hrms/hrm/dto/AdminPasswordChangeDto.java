package com.hrms.hrm.dto;

import lombok.Data;

@Data
public class AdminPasswordChangeDto {
    private String oldPassword;
    private String newPassword;
}
