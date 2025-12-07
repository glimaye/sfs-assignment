package com.sfs.interview.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GroupPerformanceDto {
    private Long groupId;
    private String groupName;
    private List<DeviceTotalTimeDto> totalOperationTimePerDevice;
    private double utilizationRateLast24Hours;
}
