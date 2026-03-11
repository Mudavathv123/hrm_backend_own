package com.hrms.hrm.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class LeaveSummaryDto {

    private long totalLeaves;
    private long pendingLeaves;
    private long approvedLeaves;
    private long rejectedLeaves;
    private long employeesOnLeaveToday;

}