package com.sfs.interview.service;

import com.sfs.interview.dto.EmployeeDto;
import com.sfs.interview.model.Employee;
import com.sfs.interview.repo.EmployeeRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface EmployeeService {
    public EmployeeDto save(EmployeeDto e);
    public List<EmployeeDto> list();
}
