package com.sfs.interview.service.impl;

import com.sfs.interview.model.TimeLog;
import com.sfs.interview.repo.TimeLogRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import java.time.Instant;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TimeLogServiceImplTest {

    @Mock
    private TimeLogRepository timeLogRepository;

    @InjectMocks
    private TimeLogServiceImpl timeLogService;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    // =========================================================================
    // Test save() method
    // =========================================================================
    @Test
    void testSave_TimeLog() {
        TimeLog log = TimeLog.builder()
                .id(1L)
                .employeeId(10L)
                .deviceId(100L)
                .startTime(Instant.now())
                .endTime(null)
                .build();

        when(timeLogRepository.save(log)).thenReturn(log);

        TimeLog saved = timeLogService.save(log);

        assertNotNull(saved);
        assertEquals(1L, saved.getId());
        verify(timeLogRepository, times(1)).save(log);
    }

    // =========================================================================
    // Test forEmployee() method
    // =========================================================================
    @Test
    void testForEmployee_ReturnLogs() {
        TimeLog log1 = TimeLog.builder().id(1L).employeeId(10L).deviceId(100L).build();
        TimeLog log2 = TimeLog.builder().id(2L).employeeId(10L).deviceId(101L).build();

        when(timeLogRepository.findByEmployeeId(10L)).thenReturn(Arrays.asList(log1, log2));

        List<TimeLog> logs = timeLogService.forEmployee(10L);

        assertEquals(2, logs.size());
        assertTrue(logs.contains(log1));
        assertTrue(logs.contains(log2));

        verify(timeLogRepository, times(1)).findByEmployeeId(10L);
    }

    @Test
    void testForEmployee_NoLogs() {
        when(timeLogRepository.findByEmployeeId(99L)).thenReturn(Collections.emptyList());

        List<TimeLog> logs = timeLogService.forEmployee(99L);

        assertNotNull(logs);
        assertTrue(logs.isEmpty());

        verify(timeLogRepository, times(1)).findByEmployeeId(99L);
    }

    // =========================================================================
    // Test countByDeviceIdAndLogoutTimeIsNull() method
    // =========================================================================
    @Test
    void testCountByDeviceIdAndLogoutTimeIsNull() {
        when(timeLogRepository.countByDeviceIdAndEndTimeIsNull(100L)).thenReturn(3);

        Integer count = timeLogService.countByDeviceIdAndLogoutTimeIsNull(100L);

        assertEquals(3, count);
        verify(timeLogRepository, times(1)).countByDeviceIdAndEndTimeIsNull(100L);
    }

    @Test
    void testCountByDeviceIdAndLogoutTimeIsNull_Zero() {
        when(timeLogRepository.countByDeviceIdAndEndTimeIsNull(101L)).thenReturn(0);

        Integer count = timeLogService.countByDeviceIdAndLogoutTimeIsNull(101L);

        assertEquals(0, count);
        verify(timeLogRepository, times(1)).countByDeviceIdAndEndTimeIsNull(101L);
    }
}
