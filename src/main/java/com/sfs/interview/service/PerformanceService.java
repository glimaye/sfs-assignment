package com.sfs.interview.service;

import com.sfs.interview.dto.GroupPerformanceDto;
import org.springframework.stereotype.Service;

@Service
public interface PerformanceService {
    GroupPerformanceDto getGroupPerformance(Long groupId);
}
