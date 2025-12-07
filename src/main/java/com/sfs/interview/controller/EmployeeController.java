package com.sfs.interview.controller;

import com.sfs.interview.dto.EmployeeDto;
import com.sfs.interview.model.Employee;
import com.sfs.interview.service.DeviceService;
import com.sfs.interview.service.EmployeeService;
import com.sfs.interview.service.TimeLogService;
import com.sfs.interview.model.TimeLog;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {
    private final EmployeeService employeeService;
    private final TimeLogService timeLogService;
    private final DeviceService deviceService;

    public EmployeeController(EmployeeService employeeService, TimeLogService timeLogService,DeviceService deviceService){
        this.employeeService = employeeService;
        this.timeLogService = timeLogService;
        this.deviceService = deviceService;
    }

    @PostMapping
    public ResponseEntity<EmployeeDto> create(@RequestBody EmployeeDto e){ return ResponseEntity.ok(employeeService.save(e)); }

    @GetMapping
    public ResponseEntity<List<EmployeeDto>> list(){ return ResponseEntity.ok(employeeService.list()); }

    // login -> create TimeLog with startTime
    @PostMapping("/{employeeId}/login/{deviceId}")
    public ResponseEntity<?> login(@PathVariable ("employeeId") Long employeeId, @PathVariable("deviceId") Long deviceId){
        // simplified: create timelog with start time
       Integer activeEmployees = timeLogService.countByDeviceIdAndLogoutTimeIsNull(deviceId);
        if (activeEmployees >= deviceService.getRequiredOperators(deviceId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,"Device is at maximum capacity");
        }
        TimeLog t = TimeLog.builder().employeeId(employeeId).deviceId(deviceId).startTime(Instant.now()).build();
        t = timeLogService.save(t);
        return ResponseEntity.ok(t);
    }

    // logout -> close latest open timelog for employee+device
    @PostMapping("/{employeeId}/logout/{deviceId}")
    public ResponseEntity<?> logout(@PathVariable("employeeId") Long employeeId, @PathVariable("deviceId") Long deviceId){
        // naive approach: find last timelog without endTime
        var list = timeLogService.forEmployee(employeeId);
        for (TimeLog t : list){
            if (t.getDeviceId()!=null && t.getDeviceId().equals(deviceId) && t.getEndTime()==null){
                t.setEndTime(Instant.now());
                timeLogService.save(t);
                return ResponseEntity.ok(t);
            }
        }
        return ResponseEntity.badRequest().body("No active session found");
    }

    @GetMapping("/{employeeId}/timelogs")
    public ResponseEntity<?> timeLogs(@PathVariable("employeeId") Long employeeId){
        return ResponseEntity.ok(timeLogService.forEmployee(employeeId));
    }
}
