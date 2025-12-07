package com.sfs.interview.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeviceTotalTimeDto {
    private Long deviceId;
    private String deviceType;
    private long totalSeconds;
}
