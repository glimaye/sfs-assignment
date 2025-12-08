package com.sfs.interview.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class GroupDto {

    private Long id;
    private String name;
    private String plantId;
    @Builder.Default
    private List<DeviceDto> devices = new ArrayList<>();
    @Builder.Default
    private List<EmployeeDto> members = new ArrayList<>();
}
