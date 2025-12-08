package com.sfs.interview.service.impl;

import com.sfs.interview.dto.EmployeeDto;
import com.sfs.interview.mapper.EmployeeMapper;
import com.sfs.interview.model.Employee;
import com.sfs.interview.repo.EmployeeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EmployeeServiceImplTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @InjectMocks
    private EmployeeServiceImpl employeeService;

    @BeforeEach
    void init() {
        MockitoAnnotations.openMocks(this);
    }

    // ------------------------- TEST SAVE() ----------------------------
    @Test
    void testSaveEmployee() {
        // GIVEN - DTO input
        EmployeeDto dto = new EmployeeDto();
        dto.setId(1L);
        dto.setFirstName("John");
        dto.setLastName("Doe");
        dto.setYearOfBirth("1995");

        // Mapper generates an Employee entity
        Employee entity = EmployeeMapper.toEntity(dto);

        // Mock repository save
        when(employeeRepository.save(any(Employee.class))).thenReturn(entity);

        // WHEN
        EmployeeDto result = employeeService.save(dto);

        // THEN
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("John", result.getFirstName());
        assertEquals("Doe", result.getLastName());
        assertEquals("1995", result.getYearOfBirth());

        verify(employeeRepository, times(1)).save(any(Employee.class));
    }

    // ------------------------- TEST list() ----------------------------
    @Test
    void testListEmployees() {

        // GIVEN - repository returns Employee entities
        Employee emp1 = Employee.builder()
                .id(1L)
                .firstName("Alice")
                .lastName("Smith")
                .yearOfBirth(Integer.valueOf("1990"))
                .build();

        Employee emp2 = Employee.builder()
                .id(2L)
                .firstName("Bob")
                .lastName("Brown")
                .yearOfBirth(Integer.valueOf("1985"))
                .build();

        when(employeeRepository.findAll()).thenReturn(Arrays.asList(emp1, emp2));

        // WHEN
        List<EmployeeDto> result = employeeService.list();

        // THEN
        assertEquals(2, result.size());

        // Validate first result
        assertEquals("Alice", result.get(0).getFirstName());
        assertEquals("Smith", result.get(0).getLastName());
        assertEquals("1990", result.get(0).getYearOfBirth());

        // Validate second result
        assertEquals("Bob", result.get(1).getFirstName());
        assertEquals("Brown", result.get(1).getLastName());
        assertEquals("1985", result.get(1).getYearOfBirth());

        verify(employeeRepository, times(1)).findAll();
    }
}
