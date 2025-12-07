package com.sfs.interview.service.impl;

import com.sfs.interview.model.TimeLog;
import com.sfs.interview.repo.TimeLogRepository;
import com.sfs.interview.service.TimeLogService;
import org.springframework.stereotype.Service;

import java.util.List;
@Service
public class TimeLogServiceImpl implements TimeLogService {
    private final TimeLogRepository repo;
    public TimeLogServiceImpl(TimeLogRepository repo){ this.repo = repo;}
    public TimeLog save(TimeLog t){ return repo.save(t);}
    public List<TimeLog> forEmployee(Long employeeId){ return repo.findByEmployeeId(employeeId);}

    @Override
    public Integer countByDeviceIdAndLogoutTimeIsNull(Long deviceId) {
        return repo.countByDeviceIdAndEndTimeIsNull(deviceId);
    }
}
