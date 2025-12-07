package com.sfs.interview.service.impl;

import com.sfs.interview.dto.DeviceTotalTimeDto;
import com.sfs.interview.dto.GroupPerformanceDto;
import com.sfs.interview.model.Device;
import com.sfs.interview.model.Employee;
import com.sfs.interview.model.Group;
import com.sfs.interview.model.TimeLog;
import com.sfs.interview.repo.GroupRepository;
import com.sfs.interview.repo.TimeLogRepository;
import com.sfs.interview.service.PerformanceService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class PerformanceServiceImpl implements PerformanceService {

    private final GroupRepository groupRepository;
    private final TimeLogRepository timeLogRepository;

    public PerformanceServiceImpl(GroupRepository groupRepository, TimeLogRepository timeLogRepository){
        this.groupRepository = groupRepository;
        this.timeLogRepository = timeLogRepository;
    }

    @Override
    public GroupPerformanceDto getGroupPerformance(Long groupId) {
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT,"Group not found"));

        Set<Employee> employees = group.getMembers();
        Set<Device> devices = group.getDevices();
        int employeeCount = employees.size();

        Instant now = Instant.now();
        Instant since = now.minus(24, ChronoUnit.HOURS);

        List<TimeLog> logs = timeLogRepository.findLogsForGroupPerformance(groupId, since, now);

        Map<Long, Long> deviceTotalSeconds = new HashMap<>();

        for (TimeLog log : logs) {
            Instant from = log.getStartTime().isBefore(since) ? since : log.getStartTime();
            Instant to = log.getEndTime() != null ? log.getEndTime() : now;

            long seconds = Duration.between(from, to).getSeconds();
            deviceTotalSeconds.merge(log.getDeviceId(), seconds, Long::sum);
        }

        // Convert to list of DTOs
        List<DeviceTotalTimeDto> deviceDtos =
                deviceTotalSeconds.entrySet().stream()
                        .map(e -> {
                            Device device = devices.stream()
                                    .filter(d -> d.getId().equals(e.getKey()))
                                    .findFirst()
                                    .orElse(null);

                            return DeviceTotalTimeDto.builder()
                                    .deviceId(e.getKey())
                                    .deviceType(device != null ? device.getDeviceId() : "Unknown Device")
                                    .totalSeconds(e.getValue())
                                    .build();
                        })
                        .collect(Collectors.toList());


        // Calculate utilization rate (last 24 hrs)

        long totalActiveSeconds = deviceTotalSeconds.values()
                .stream().mapToLong(Long::longValue).sum();

        double utilizationRate;

        if (employeeCount == 0) {
            utilizationRate = 0.0;
        } else {
            long maxPossibleSeconds = (long) employeeCount * 24 * 3600;
            utilizationRate = (totalActiveSeconds / (double) maxPossibleSeconds) * 100;
        }

        return GroupPerformanceDto.builder()
                .groupId(group.getId())
                .groupName(group.getName())
                .totalOperationTimePerDevice(deviceDtos)
                .utilizationRateLast24Hours(utilizationRate)
                .build();
    }
}
