package com.corder.crmapp.service;

import com.corder.crmapp.model.Employee;
import com.corder.crmapp.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;

    private static final List<String> STATUSES = List.of("ACTIVE", "INACTIVE", "ON_LEAVE");

    @Override
    @Transactional(readOnly = true)
    public Page<Employee> searchEmployees(String keyword, String department, String status, int page, int size, String sortField, String sortDirection) {

        Sort.Direction direction = "desc".equalsIgnoreCase(sortDirection)
                ? Sort.Direction.DESC
                : Sort.Direction.ASC;
        // Map camelCase sort fields to entity fields
        String resolvedSort = switch (sortField != null ? sortField : "firstName") {
            case "fullName" -> "firstName";
            case "department" -> "department";
            case "salary" -> "salary";
            case "status" -> "status";
            case "hireDate" -> "hireDate";
            case "jobTitle" -> "jobTitle";
            default -> "firstName";
        };

        Pageable pageable = PageRequest.of(
                Math.max(page, 0),
                (size > 0 && size <= 100) ? size : 10,
                Sort.by(direction, resolvedSort)
        );

        String searchKeyWord = (keyword != null && !keyword.isBlank()) ? keyword.trim() : null;
        String searchDepartment = (department != null && !department.isBlank()) ? department.trim() : null;
        String searchStatus = (status != null && !status.isBlank()) ? status.trim() : null;

        return employeeRepository.searchEmployees(searchKeyWord, searchDepartment, searchStatus, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Employee> findByIdEmployee(Long id) {
        return employeeRepository.findById(id);
    }

    @Override
    public Employee saveEmployee(Employee employee) {
        log.debug("Saving employee: {}", employee.getFullName());
        return employeeRepository.save(employee);
    }

    @Override
    public void deleteByIdEmployee(Long id) {
        log.debug("Deleting employee id={}", id);
        employeeRepository.deleteById(id);
    }

    // ── Dropdowns ─
    @Override
    @Transactional(readOnly = true)
    public List<String> findAllDepartments() {
        return employeeRepository.findAllDepartments();
    }

    @Override
    public List<String> getAllStatuses() {
        return STATUSES;
    }

    // ── Dashboard Status
    @Override
    @Transactional(readOnly = true)
    public long countTotal() {
        return employeeRepository.count();
    }

    @Override
    @Transactional(readOnly = true)
    public long countActive() {
        return employeeRepository.countByStatus("ACTIVE");
    }

    @Override
    @Transactional(readOnly = true)
    public long countInactive() {
        return employeeRepository.countByStatus("INACTIVE");
    }

    @Override
    @Transactional(readOnly = true)
    public long countOnLeave() {
        return employeeRepository.countByStatus("ON_LEAVE");
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Long> countByDepartment() {
        Map<String, Long> result = new LinkedHashMap<>();
        employeeRepository.countByDepartment()
                .forEach(row -> result.put((String) row[0], (Long) row[1]));
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isEmailTaken(String email, Long excludeId) {
        if (excludeId == null) {
            return employeeRepository.existsByEmail(email);
        }
        return employeeRepository.existsByEmailAndIdNot(email, excludeId);
    }
}
