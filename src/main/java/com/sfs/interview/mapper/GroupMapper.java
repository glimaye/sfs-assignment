package com.sfs.interview.mapper;

import com.sfs.interview.dto.DeviceDto;
import com.sfs.interview.dto.EmployeeDto;
import com.sfs.interview.dto.GroupDto;
import com.sfs.interview.model.Employee;
import com.sfs.interview.model.Group;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.stream.Collectors;

public class GroupMapper {

    public static GroupDto toDTO(Group group) {
        if (group == null) return null;

        List<DeviceDto> deviceDTOs = group.getDevices()
                .stream()
                .map(DeviceMapper::toDTO)
                .toList();

        List<EmployeeDto> employeeDTOs = group.getMembers()
                .stream()
                .map(EmployeeMapper::toDTO)
                .toList();

        GroupDto dto = new GroupDto();
        dto.setId(group.getId());
        dto.setName(group.getName());
        dto.setPlantId(group.getPlantId());
        dto.setDevices(deviceDTOs);
        dto.setMembers(employeeDTOs);

        return dto;
    }


    public static Group toEntity(GroupDto dto) {
        if (dto == null) return null;

        Group group = new Group();
        group.setId(dto.getId());
        group.setName(dto.getName());
        group.setPlantId(dto.getPlantId());

        // map child lists ONLY if present
        if (dto.getDevices() != null) {
            group.setDevices(
                    dto.getDevices().stream()
                            .map(DeviceMapper::toEntity)
                            .collect(Collectors.toSet()));

        }

        if (dto.getMembers() != null) {
            group.setMembers(
                    dto.getMembers().stream()
                            .map(EmployeeMapper::toEntity)
                            .collect(Collectors.toSet()));

        }

        return group;
    }

}
