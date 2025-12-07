package com.sfs.interview.service;

import com.sfs.interview.model.Device;
import com.sfs.interview.model.Group;
import com.sfs.interview.repo.DeviceRepository;
import com.sfs.interview.repo.GroupRepository;
import com.sfs.interview.repo.EmployeeRepository;
import com.sfs.interview.service.impl.GroupServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;

public class GroupServiceTest {

    private GroupRepository groupRepository;
    private DeviceRepository deviceRepository;
    private EmployeeRepository employeeRepository;
    private GroupService groupService;

    @BeforeEach
    void setup(){
        groupRepository = Mockito.mock(GroupRepository.class);
        deviceRepository = Mockito.mock(DeviceRepository.class);
        employeeRepository = Mockito.mock(EmployeeRepository.class);
        groupService = new GroupServiceImpl(groupRepository, deviceRepository, employeeRepository);
    }

    @Test
    void assignDeviceDifferentPlantShouldFail(){
        Group g = Group.builder().id(1L).plantId("plant-A").build();
        Device d = Device.builder().id(2L).plantId("plant-B").build();

        Mockito.when(groupRepository.findById(1L)).thenReturn(Optional.of(g));
        Mockito.when(deviceRepository.findById(2L)).thenReturn(Optional.of(d));

        assertThrows(IllegalArgumentException.class, () -> groupService.assignDeviceToGroup(1L, 2L));
    }
}
