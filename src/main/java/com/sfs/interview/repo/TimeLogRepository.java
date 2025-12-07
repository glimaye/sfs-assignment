package com.sfs.interview.repo;

import com.sfs.interview.model.TimeLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;

public interface TimeLogRepository extends JpaRepository<TimeLog, Long> {
    List<TimeLog> findByEmployeeId(Long employeeId);
    Integer countByDeviceIdAndEndTimeIsNull( Long deviceId);

    @Query("""
        SELECT t FROM TimeLog t
        WHERE t.employeeId IN (
            SELECT e.id FROM Group g JOIN g.members e WHERE g.id = :groupId
        )
        AND t.deviceId IN (
            SELECT d.id FROM Group g JOIN g.devices d WHERE g.id = :groupId
        )
        AND t.startTime <= :now
        AND (t.endTime IS NULL OR t.endTime >= :since)
    """)
    List<TimeLog> findLogsForGroupPerformance(
            @Param("groupId") Long groupId,
            @Param("since") Instant since,
            @Param("now") Instant now
    );
}
