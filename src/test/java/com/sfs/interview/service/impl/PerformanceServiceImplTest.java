package com.sfs.interview.service.impl;

import com.sfs.interview.dto.DeviceTotalTimeDto;
import com.sfs.interview.dto.GroupPerformanceDto;
import com.sfs.interview.model.Device;
import com.sfs.interview.model.Employee;
import com.sfs.interview.model.Group;
import com.sfs.interview.model.TimeLog;
import com.sfs.interview.repo.GroupRepository;
import com.sfs.interview.repo.TimeLogRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PerformanceServiceImplTest {

    @Mock
    private GroupRepository groupRepository;

    @Mock
    private TimeLogRepository timeLogRepository;

    @InjectMocks
    private PerformanceServiceImpl performanceService;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    // =========================================================================
    // Test: Group not found
    // =========================================================================
    @Test
    void testGetGroupPerformance_GroupNotFound() {
        when(groupRepository.findById(1L)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () ->
                performanceService.getGroupPerformance(1L));

        assertEquals("Group not found", ex.getReason());
        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
    }

    // =========================================================================
    // Test: No employees, no devices, no logs
    // =========================================================================
    @Test
    void testGetGroupPerformance_EmptyGroup() {
        Group group = Group.builder()
                .id(1L)
                .name("Group-A")
                .members(new HashSet<>())
                .devices(new HashSet<>())
                .build();

        when(groupRepository.findById(1L)).thenReturn(Optional.of(group));
        when(timeLogRepository.findLogsForGroupPerformance(eq(1L), any(), any()))
                .thenReturn(Collections.emptyList());

        GroupPerformanceDto result = performanceService.getGroupPerformance(1L);

        assertNotNull(result);
        assertEquals(1L, result.getGroupId());
        assertEquals("Group-A", result.getGroupName());
        assertEquals(0.0, result.getUtilizationRateLast24Hours());
        assertTrue(result.getTotalOperationTimePerDevice().isEmpty());
    }

    // =========================================================================
    // Test: Normal case with logs
    // =========================================================================
    @Test
    void testGetGroupPerformance_WithLogs() {
        Employee emp1 = Employee.builder().id(10L).firstName("John").lastName("Doe").build();
        Employee emp2 = Employee.builder().id(11L).firstName("Jane").lastName("Smith").build();

        Device dev1 = Device.builder().id(100L).deviceId("Device-100").build();
        Device dev2 = Device.builder().id(101L).deviceId("Device-101").build();

        Group group = Group.builder()
                .id(1L)
                .name("Group-A")
                .members(new HashSet<>(Arrays.asList(emp1, emp2)))
                .devices(new HashSet<>(Arrays.asList(dev1, dev2)))
                .build();

        Instant now = Instant.now();
        Instant twoHoursAgo = now.minusSeconds(2 * 3600);
        Instant oneHourAgo = now.minusSeconds(3600);

        TimeLog log1 = TimeLog.builder()
                .deviceId(100L)
                .startTime(twoHoursAgo)
                .endTime(oneHourAgo)
                .build();

        TimeLog log2 = TimeLog.builder()
                .deviceId(101L)
                .startTime(oneHourAgo)
                .endTime(null) // ongoing log
                .build();

        when(groupRepository.findById(1L)).thenReturn(Optional.of(group));
        when(timeLogRepository.findLogsForGroupPerformance(eq(1L), any(), any()))
                .thenReturn(Arrays.asList(log1, log2));

        GroupPerformanceDto result = performanceService.getGroupPerformance(1L);

        assertNotNull(result);
        assertEquals(1L, result.getGroupId());
        assertEquals("Group-A", result.getGroupName());

        assertEquals(2, result.getTotalOperationTimePerDevice().size());

        // Device 100 total seconds ~ 3600
        DeviceTotalTimeDto dto100 = result.getTotalOperationTimePerDevice().stream()
                .filter(d -> d.getDeviceId().equals(100L))
                .findFirst().orElse(null);
        assertNotNull(dto100);
        assertEquals("Device-100", dto100.getDeviceType());
        assertTrue(dto100.getTotalSeconds() >= 3599); // allow 1 sec difference

        // Device 101 total seconds ~ from oneHourAgo to now
        DeviceTotalTimeDto dto101 = result.getTotalOperationTimePerDevice().stream()
                .filter(d -> d.getDeviceId().equals(101L))
                .findFirst().orElse(null);
        assertNotNull(dto101);
        assertEquals("Device-101", dto101.getDeviceType());
        assertTrue(dto101.getTotalSeconds() >= 3599);

        // Utilization rate = (sum of totalActiveSeconds) / (2 employees * 24*3600) *100
        double totalActive = dto100.getTotalSeconds() + dto101.getTotalSeconds();
        double expectedUtilization = (totalActive / (2 * 24 * 3600.0)) * 100;
        assertEquals(expectedUtilization, result.getUtilizationRateLast24Hours(), 0.1);
    }

    // =========================================================================
    // Test: Employees exist but no logs
    // =========================================================================
    @Test
    void testGetGroupPerformance_EmployeesNoLogs() {
        Employee emp1 = Employee.builder().id(10L).firstName("John").lastName("Doe").build();
        Group group = Group.builder()
                .id(1L)
                .name("Group-B")
                .members(new HashSet<>(Collections.singletonList(emp1)))
                .devices(new HashSet<>())
                .build();

        when(groupRepository.findById(1L)).thenReturn(Optional.of(group));
        when(timeLogRepository.findLogsForGroupPerformance(eq(1L), any(), any()))
                .thenReturn(Collections.emptyList());

        GroupPerformanceDto result = performanceService.getGroupPerformance(1L);

        assertNotNull(result);
        assertEquals(0.0, result.getUtilizationRateLast24Hours());
        assertTrue(result.getTotalOperationTimePerDevice().isEmpty());
    }
}
