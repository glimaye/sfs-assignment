package com.sfs.interview.repo;

import com.sfs.interview.model.TimeLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TimeLogRepository extends JpaRepository<TimeLog, Long> {
    List<TimeLog> findByEmployeeId(Long employeeId);
    Integer countByDeviceIdAndEndTimeIsNull( Long deviceId);
}
