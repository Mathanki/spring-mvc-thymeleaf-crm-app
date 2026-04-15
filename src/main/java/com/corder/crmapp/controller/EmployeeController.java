package com.corder.crmapp.controller;

import com.corder.crmapp.model.Employee;
import com.corder.crmapp.service.EmployeeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/employees")
@RequiredArgsConstructor
@Slf4j
public class EmployeeController {
    private final EmployeeService employeeService;

    // ── Default page size options ──────────────────────────────────
    private static final int[] PAGE_SIZE_OPTIONS = {5, 10, 25, 50};

    // ================================================================
    // LIST  –  GET /employees
    // ================================================================
    @GetMapping
    public String listEmployees(
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "") String department,
            @RequestParam(defaultValue = "") String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "firstName") String sortField,
            @RequestParam(defaultValue = "asc") String sortDir,
            Model model) {

        Page<Employee> employeePage = employeeService.searchEmployees(
                keyword, department, status, page, size, sortField, sortDir);

        // Reverse sort direction for toggle links
        String reverseSortDir = "asc".equalsIgnoreCase(sortDir) ? "desc" : "asc";

        // ── Model attributes ──────────────────────────────────────
        model.addAttribute("employees", employeePage.getContent());
        model.addAttribute("currentPage", employeePage.getNumber());
        model.addAttribute("totalPages", employeePage.getTotalPages());
        model.addAttribute("totalElements", employeePage.getTotalElements());
        model.addAttribute("pageSize", size);
        model.addAttribute("pageSizeOptions", PAGE_SIZE_OPTIONS);
        model.addAttribute("sortField", sortField);
        model.addAttribute("sortDir", sortDir);
        model.addAttribute("reverseSortDir", reverseSortDir);

        // Filters (keep in form)
        model.addAttribute("keyword", keyword);
        model.addAttribute("department", department);
        model.addAttribute("status", status);

        // Dropdowns
        model.addAttribute("departments", employeeService.findAllDepartments());
        model.addAttribute("statuses", employeeService.getAllStatuses());

        // Stats for summary bar
        model.addAttribute("totalCount", employeeService.countTotal());
        model.addAttribute("activeCount", employeeService.countActive());
        model.addAttribute("inactiveCount", employeeService.countInactive());
        model.addAttribute("onLeaveCount", employeeService.countOnLeave());

        return "employees/list";
    }

    // ================================================================
    // REDIRECT root  –  GET /
    // ================================================================
    @GetMapping("/")
    public String root() {
        return "redirect:/employees";
    }

    // ================================================================
    // SHOW NEW FORM  –  GET /employees/new
    // ================================================================
    @GetMapping("/new")
    public String showNewForm(Model model) {
        model.addAttribute("employee", new Employee());
        model.addAttribute("departments", employeeService.findAllDepartments());
        model.addAttribute("statuses", employeeService.getAllStatuses());
        model.addAttribute("pageTitle", "Add New Employee");
        model.addAttribute("formAction", "/employees/save");
        return "employees/form";
    }

    // ================================================================
    // SAVE (create)  –  POST /employees/save
    // ================================================================
    @PostMapping("/save")
    public String saveEmployee(
            @Valid @ModelAttribute("employee") Employee employee,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes) {

        // Email uniqueness check
        if (!result.hasFieldErrors("email") &&
                employeeService.isEmailTaken(employee.getEmail(), null)) {
            result.rejectValue("email", "email.taken",
                    "This email address is already in use.");
        }

        if (result.hasErrors()) {
            model.addAttribute("departments", employeeService.findAllDepartments());
            model.addAttribute("statuses", employeeService.getAllStatuses());
            model.addAttribute("pageTitle", "Add New Employee");
            model.addAttribute("formAction", "/employees/save");
            return "employees/form";
        }

        Employee saved = employeeService.saveEmployee(employee);
        redirectAttributes.addFlashAttribute("successMessage",
                "Employee " + saved.getFullName() + "created successfully!");
        return "redirect:/employees";
    }

    // ================================================================
    // SHOW EDIT FORM  –  GET /employees/{id}/edit
    // ================================================================
    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model,
                               RedirectAttributes redirectAttributes) {
        return employeeService.findByIdEmployee(id)
                .map(emp -> {
                    model.addAttribute("employee", emp);
                    model.addAttribute("departments", employeeService.findAllDepartments());
                    model.addAttribute("statuses", employeeService.getAllStatuses());
                    model.addAttribute("pageTitle", "Edit Employee");
                    model.addAttribute("formAction", "/employees/" + id + "/update");
                    return "employees/form";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("errorMessage",
                            "Employee with ID " + id + " not found.");
                    return "redirect:/employees";
                });
    }

    // ================================================================
    // UPDATE  –  POST /employees/{id}/update
    // ================================================================
    @PostMapping("/{id}/update")
    public String updateEmployee(
            @PathVariable Long id,
            @Valid @ModelAttribute("employee") Employee employee,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes) {

        employee.setId(id);

        // Email uniqueness check (exclude self)
        if (!result.hasFieldErrors("email") &&
                employeeService.isEmailTaken(employee.getEmail(), id)) {
            result.rejectValue("email", "email.taken",
                    "This email address is already in use.");
        }

        if (result.hasErrors()) {
            model.addAttribute("departments", employeeService.findAllDepartments());
            model.addAttribute("statuses", employeeService.getAllStatuses());
            model.addAttribute("pageTitle", "Edit Employee");
            model.addAttribute("formAction", "/employees/" + id + "/update");
            return "employees/form";
        }

        // Preserve createdAt from existing record
        employeeService.findByIdEmployee(id).ifPresent(existing ->
                employee.setCreatedAt(existing.getCreatedAt()));

        Employee updated = employeeService.saveEmployee(employee);
        redirectAttributes.addFlashAttribute("successMessage",
                "Employee " + updated.getFullName() + " updated successfully!");
        return "redirect:/employees";
    }

    // ================================================================
    // DELETE  –  GET /employees/{id}/delete
    // ================================================================
    @GetMapping("/{id}/delete")
    public String deleteEmployee(@PathVariable Long id,
                                 RedirectAttributes redirectAttributes) {
        employeeService.findByIdEmployee(id).ifPresentOrElse(
                emp -> {
                    employeeService.deleteByIdEmployee(id);
                    redirectAttributes.addFlashAttribute("successMessage",
                            "Employee " + emp.getFullName() + " deleted successfully.");
                },
                () -> redirectAttributes.addFlashAttribute("errorMessage",
                        "Employee with ID " + id + " not found.")
        );
        return "redirect:/employees";
    }

    // ================================================================
    // VIEW DETAILS  –  GET /employees/{id}
    // ================================================================
    @GetMapping("/{id}")
    public String viewEmployee(@PathVariable Long id, Model model,
                               RedirectAttributes redirectAttributes) {
        return employeeService.findByIdEmployee(id)
                .map(emp -> {
                    model.addAttribute("employee", emp);
                    return "employees/view";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("errorMessage",
                            "Employee not found.");
                    return "redirect:/employees";
                });
    }
}
