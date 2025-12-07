package com.sfs.interview.service;

import com.sfs.interview.dto.GroupDto;
import com.sfs.interview.model.Device;
import com.sfs.interview.model.Group;
import com.sfs.interview.model.Employee;
import com.sfs.interview.repo.DeviceRepository;
import com.sfs.interview.repo.GroupRepository;
import com.sfs.interview.repo.EmployeeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public interface GroupService {

    GroupDto assignDeviceToGroup(Long groupId, Long deviceId);
    GroupDto addMember(Long groupId, Long employeeId);
    GroupDto save(GroupDto g);
    List<GroupDto> list();
}
