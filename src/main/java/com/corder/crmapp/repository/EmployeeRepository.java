package com.corder.crmapp.repository;

import com.corder.crmapp.model.Employee;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    // ── Full-text search across name, email, department, job title ─
    @Query("""
            SELECT e FROM Employee e
            WHERE (:keyword IS NULL OR :keyword = ''
                OR LOWER(e.firstName)  LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR LOWER(e.lastName)   LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR LOWER(e.email)      LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR LOWER(e.department) LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR LOWER(e.jobTitle)   LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR LOWER(CONCAT(e.firstName,' ',e.lastName)) LIKE LOWER(CONCAT('%', :keyword, '%'))
            )
            AND (:department IS NULL OR :department = '' OR e.department = :department)
            AND (:status     IS NULL OR :status     = '' OR e.status     = :status)
            """)
    Page<Employee> searchEmployees(
            @Param("keyword") String keyword,
            @Param("department") String department,
            @Param("status") String status,
            Pageable pageable
    );

    // ── Distinct departments for filter dropdown ──────────────────
    @Query("SELECT DISTINCT e.department FROM Employee e ORDER BY e.department")
    List<String> findAllDepartments();

    // ── Count by status ───────────────────────────────────────────
    long countByStatus(String status);

    // ── Count by department ───────────────────────────────────────
    @Query("SELECT e.department, COUNT(e) FROM Employee e GROUP BY e.department ORDER BY COUNT(e) DESC")
    List<Object[]> countByDepartment();

    // ── Check email uniqueness (exclude self on update) ───────────
    boolean existsByEmailAndIdNot(String email, Long id);

    boolean existsByEmail(String email);

}
