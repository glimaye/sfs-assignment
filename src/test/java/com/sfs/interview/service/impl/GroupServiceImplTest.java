package com.sfs.interview.service.impl;

import com.sfs.interview.dto.GroupDto;
import com.sfs.interview.mapper.GroupMapper;
import com.sfs.interview.model.Device;
import com.sfs.interview.model.Employee;
import com.sfs.interview.model.Group;
import com.sfs.interview.repo.DeviceRepository;
import com.sfs.interview.repo.EmployeeRepository;
import com.sfs.interview.repo.GroupRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GroupServiceImplTest {

    @Mock
    private GroupRepository groupRepository;

    @Mock
    private DeviceRepository deviceRepository;

    @Mock
    private EmployeeRepository employeeRepository;

    @InjectMocks
    private GroupServiceImpl groupService;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    // =========================================================================
    // assignDeviceToGroup() TESTS
    // =========================================================================

    @Test
    void testAssignDeviceToGroup_GroupNotFound() {
        when(groupRepository.findById(1L)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () ->
                groupService.assignDeviceToGroup(1L, 100L));

        assertEquals("Group not found", ex.getReason());
        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
    }

    @Test
    void testAssignDeviceToGroup_DeviceNotFound() {
        Group group = Group.builder()
                .id(1L).name("Group-A").plantId("P1")
                .build();

        when(groupRepository.findById(1L)).thenReturn(Optional.of(group));
        when(deviceRepository.findById(100L)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () ->
                groupService.assignDeviceToGroup(1L, 100L));

        assertEquals("Device not found", ex.getReason());
    }

    @Test
    void testAssignDeviceToGroup_PlantMismatch() {
        Group group = Group.builder()
                .id(1L).name("Group-A").plantId("P1")
                .build();

        Device device = Device.builder()
                .id(100L).deviceId("D1").plantId("P2")
                .build();

        when(groupRepository.findById(1L)).thenReturn(Optional.of(group));
        when(deviceRepository.findById(100L)).thenReturn(Optional.of(device));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () ->
                groupService.assignDeviceToGroup(1L, 100L));

        assertEquals("Group and Device must belong to same plant", ex.getReason());
    }

    @Test
    void testAssignDeviceToGroup_Success() {
        Group group = Group.builder()
                .id(1L).name("Group-A").plantId("P1")
                .build();


        Device device = Device.builder()
                .id(100L).deviceId("D1").plantId("P1")
                .build();

        if (group.getDevices() == null) group.setDevices(new HashSet<>());
        if (group.getMembers() == null) group.setMembers(new HashSet<>());

        when(groupRepository.findById(1L)).thenReturn(Optional.of(group));
        when(deviceRepository.findById(100L)).thenReturn(Optional.of(device));
        when(groupRepository.save(group)).thenReturn(group);

        GroupDto result = groupService.assignDeviceToGroup(1L, 100L);

        assertNotNull(result);
        assertTrue(group.getDevices().contains(device));
        verify(groupRepository, times(1)).save(group);
    }

    // =========================================================================
    // addMember() TESTS
    // =========================================================================

    @Test
    void testAddMember_GroupNotFound() {
        when(groupRepository.findById(1L)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () ->
                groupService.addMember(1L, 50L));

        assertEquals("Group not found", ex.getReason());
    }

    @Test
    void testAddMember_EmployeeNotFound() {
        Group group = Group.builder()
                .id(1L).name("Group-A").plantId("P1")
                .build();

        when(groupRepository.findById(1L)).thenReturn(Optional.of(group));
        when(employeeRepository.findById(50L)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () ->
                groupService.addMember(1L, 50L));

        assertEquals("Employee not found", ex.getReason());
    }

    @Test
    void testAddMember_Success() {
        Group group = Group.builder()
                .id(1L).name("Group-A").plantId("P1")
                .build();

        Employee employee = Employee.builder()
                .id(50L)
                .firstName("John").lastName("Doe")
                .build();
        if (group.getDevices() == null) group.setDevices(new HashSet<>());
        if (group.getMembers() == null) group.setMembers(new HashSet<>());

        when(groupRepository.findById(1L)).thenReturn(Optional.of(group));
        when(employeeRepository.findById(50L)).thenReturn(Optional.of(employee));
        when(groupRepository.save(group)).thenReturn(group);

        GroupDto result = groupService.addMember(1L, 50L);

        assertNotNull(result);
        assertTrue(group.getMembers().contains(employee));
        verify(groupRepository).save(group);
    }

    // =========================================================================
    // save() TEST
    // =========================================================================

    @Test
    void testSave() {
        Group group = Group.builder()
                .id(1L).name("Group-X").plantId("P1")
                .build();

        when(groupRepository.save(any(Group.class))).thenReturn(group);

        GroupDto dto = GroupMapper.toDTO(group);
        GroupDto result = groupService.save(dto);

        assertEquals("Group-X", result.getName());
        verify(groupRepository, times(1)).save(any(Group.class));
    }

    // =========================================================================
    // list() TEST
    // =========================================================================

    @Test
    void testList() {
        Group g1 = Group.builder().id(1L).name("G1").plantId("P1").build();
        Group g2 = Group.builder().id(2L).name("G2").plantId("P2").build();

        when(groupRepository.findAll()).thenReturn(Arrays.asList(g1, g2));


        List<GroupDto> list = groupService.list();

        assertEquals(2, list.size());
        assertEquals("G1", list.get(0).getName());
        assertEquals("G2", list.get(1).getName());

        verify(groupRepository).findAll();
    }
}
