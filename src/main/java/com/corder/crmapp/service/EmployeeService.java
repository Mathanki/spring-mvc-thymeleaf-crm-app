package com.corder.crmapp.service;

import com.corder.crmapp.model.Employee;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface EmployeeService {
    Page<Employee> searchEmployees(String keyword,
                                   String department,
                                   String status,
                                   int page,
                                   int size,
                                   String sortField,
                                   String sortDirection);
    Optional<Employee> findByIdEmployee(Long id);
    Employee saveEmployee(Employee employee);
    void deleteByIdEmployee(Long id);
    List<String> findAllDepartments();
    List<String> getAllStatuses();
    long countTotal();
    long countActive();
    long countInactive();
    long countOnLeave();
    Map<String, Long> countByDepartment();
    boolean isEmailTaken(String email, Long excludeId);
}
