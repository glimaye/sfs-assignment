package com.sfs.interview.mapper;

import com.sfs.interview.dto.EmployeeDto;
import com.sfs.interview.model.Employee;

public class EmployeeMapper {
    public static EmployeeDto toDTO(Employee e) {
        if (e == null) return null;
        return new EmployeeDto(
                e.getId(),
                e.getFirstName(),
                e.getLastName(),
                String.valueOf(e.getYearOfBirth())
        );
    }

    public static Employee toEntity(EmployeeDto dto) {
        if (dto == null) return null;
        Employee emp = new Employee();
        emp.setId(dto.getId());
        emp.setFirstName(dto.getFirstName());
        emp.setLastName(dto.getLastName());
        emp.setYearOfBirth(Integer.parseInt(dto.getYearOfBirth()));
        return emp;
    }
}
