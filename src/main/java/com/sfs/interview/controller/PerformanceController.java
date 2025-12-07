package com.sfs.interview.controller;

import com.sfs.interview.service.PerformanceService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/performance")
public class PerformanceController {

    private final PerformanceService performanceService;

    public PerformanceController(PerformanceService performanceService){
        this.performanceService = performanceService;
    }

    // A simple stub for group performance; a full implementation would aggregate TimeLog data
    @GetMapping("/group/{groupId}/performance")
    public ResponseEntity<?> groupPerformance(@PathVariable("groupId") Long groupId){
        return ResponseEntity.ok(performanceService.getGroupPerformance(groupId));
    }
}

