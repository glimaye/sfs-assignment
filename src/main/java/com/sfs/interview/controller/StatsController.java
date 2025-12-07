package com.sfs.interview.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/stats")
public class StatsController {

    // A simple stub for group performance; a full implementation would aggregate TimeLog data
    @GetMapping("/group/{groupId}/performance")
    public ResponseEntity<?> groupPerformance(@PathVariable("groupId") Long groupId){
        // return a placeholder; in a real app, compute totals and utilization
        return ResponseEntity.ok(Map.of(
                "groupId", groupId,
                "message", "Implementation should compute total operation time per device and utilization in last 24 hours"
        ));
    }
}
