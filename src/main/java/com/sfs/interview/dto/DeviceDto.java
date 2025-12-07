package com.sfs.interview.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DeviceDto {
    private Long id;
    private String deviceId;
    private String type;
    private String plantId;
    private int requiredOperators;
//    private List<GroupDto> devices;
//    private List<EmployeeDto> members;


}
