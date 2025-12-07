package com.sfs.interview.service;

import com.sfs.interview.model.TimeLog;
import com.sfs.interview.repo.TimeLogRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface TimeLogService {
    public TimeLog save(TimeLog t);
    public List<TimeLog> forEmployee(Long employeeId);
 Integer countByDeviceIdAndLogoutTimeIsNull(Long deviceId);

}
