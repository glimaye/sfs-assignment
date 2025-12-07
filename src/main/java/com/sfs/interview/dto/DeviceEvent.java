package com.sfs.interview.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DeviceEvent {
    private String deviceId;
    private String status;
    private String type;
    private Long plantId;
    private Integer requiredOperators;
    private Instant timestamp;
}
