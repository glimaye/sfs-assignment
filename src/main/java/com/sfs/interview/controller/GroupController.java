package com.sfs.interview.controller;

import com.sfs.interview.dto.EmployeeDto;
import com.sfs.interview.dto.GroupDto;
import com.sfs.interview.model.Group;
import com.sfs.interview.repo.GroupRepository;
import com.sfs.interview.service.GroupService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/groups")
public class GroupController {
    private final GroupService service;

    public GroupController(GroupRepository repo, GroupService service){ this.service = service; }

    @GetMapping
    public ResponseEntity<List<GroupDto>> list(){ return ResponseEntity.ok(service.list()); }

    @PostMapping
    public ResponseEntity<GroupDto> create(@RequestBody GroupDto g){ return ResponseEntity.ok(service.save(g)); }

    @PostMapping("/{groupId}/devices/{deviceId}")
    public ResponseEntity<?> assignDevice(@PathVariable("groupId") Long groupId, @PathVariable("deviceId") Long deviceId){
        return ResponseEntity.ok(service.assignDeviceToGroup(groupId, deviceId));
    }

    @PostMapping("/{groupId}/members/{employeeId}")
    public ResponseEntity<?> addMember(@PathVariable("groupId") Long groupId, @PathVariable("employeeId") Long employeeId){
        return ResponseEntity.ok(service.addMember(groupId, employeeId));
    }
}
