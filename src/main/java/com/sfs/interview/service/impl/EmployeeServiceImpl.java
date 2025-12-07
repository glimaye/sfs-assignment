package com.sfs.interview.service.impl;

import com.sfs.interview.dto.EmployeeDto;
import com.sfs.interview.mapper.EmployeeMapper;
import com.sfs.interview.model.Employee;
import com.sfs.interview.repo.EmployeeRepository;
import com.sfs.interview.service.EmployeeService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository repo;

    public EmployeeServiceImpl(EmployeeRepository repo) {
        this.repo = repo;
    }

    @Override
    public EmployeeDto save(EmployeeDto dto) {
        Employee entity = EmployeeMapper.toEntity(dto);
        Employee saved = repo.save(entity);
        return EmployeeMapper.toDTO(saved);
    }

    @Override
    public List<EmployeeDto> list() {
        return repo.findAll()
                .stream()
                .map(EmployeeMapper::toDTO)
                .collect(Collectors.toList());
    }
}

