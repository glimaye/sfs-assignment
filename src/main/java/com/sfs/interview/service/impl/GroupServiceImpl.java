package com.sfs.interview.service.impl;

import com.sfs.interview.dto.GroupDto;
import com.sfs.interview.mapper.EmployeeMapper;
import com.sfs.interview.mapper.GroupMapper;
import com.sfs.interview.model.Device;
import com.sfs.interview.model.Employee;
import com.sfs.interview.model.Group;
import com.sfs.interview.repo.DeviceRepository;
import com.sfs.interview.repo.EmployeeRepository;
import com.sfs.interview.repo.GroupRepository;
import com.sfs.interview.service.GroupService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class GroupServiceImpl implements GroupService {

    private final GroupRepository groupRepository;
    private final DeviceRepository deviceRepository;
    private final EmployeeRepository employeeRepository;

    public GroupServiceImpl(GroupRepository groupRepository,
                            DeviceRepository deviceRepository,
                            EmployeeRepository employeeRepository) {
        this.groupRepository = groupRepository;
        this.deviceRepository = deviceRepository;
        this.employeeRepository = employeeRepository;
    }

    @Override
    @Transactional
    public GroupDto assignDeviceToGroup(Long groupId, Long deviceId) {

        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT,"Group not found"));

        Device device = deviceRepository.findById(deviceId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT,"Device not found"));

        // validation: both must belong to same plant
        if (group.getPlantId() == null || device.getPlantId() == null ||
                !group.getPlantId().equals(device.getPlantId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,"Group and Device must belong to same plant");
        }

        group.getDevices().add(device);
        Group saved = groupRepository.save(group);

        return GroupMapper.toDTO(saved);
    }

    @Override
    @Transactional
    public GroupDto addMember(Long groupId, Long employeeId) {

        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT,"Group not found"));

        Employee emp = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT,"Employee not found"));

        group.getMembers().add(emp);
        Group saved = groupRepository.save(group);

        return GroupMapper.toDTO(saved);
    }

    @Override
    public GroupDto save(GroupDto g) {
        Group entity = GroupMapper.toEntity(g);
        Group saved = groupRepository.save(entity);
        return GroupMapper.toDTO(saved);
    }

    @Override
    public List<GroupDto> list() {
        return groupRepository.findAll()
                .stream()
                .map(GroupMapper::toDTO)
                .collect(Collectors.toList());
    }
}

