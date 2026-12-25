
package com.certed.trainerbackend.controller;

import com.certed.trainerbackend.entity.AccountStatus;
import com.certed.trainerbackend.entity.Employee;
import com.certed.trainerbackend.service.EmployeeService;
import java.util.Set;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.access.AccessDeniedException;
import java.util.stream.Collectors;


import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/employees")
@CrossOrigin(origins = "*")
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    // =========================================
    // GET CURRENT LOGGED-IN EMPLOYEE PROFILE
    // =========================================

    @GetMapping("/my-profile")
    public ResponseEntity<Employee> getMyProfile(Principal principal) {

        if (principal == null || principal.getName() == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        return employeeService.getEmployeeByEmail(principal.getName())
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // =========================================
    // GET ALL EMPLOYEES
    // =========================================

  // =========================================
// GET ALL EMPLOYEES
// ADMIN OR AUTHORIZED SUB-ADMIN
// =========================================

@GetMapping
public ResponseEntity<List<Employee>> getAllEmployees(
        Authentication authentication) {

    if (authentication == null) {
        throw new AccessDeniedException("Authentication required");
    }

    boolean isAdmin = authentication.getAuthorities()
            .stream()
            .map(GrantedAuthority::getAuthority)
            .anyMatch("ROLE_ADMIN"::equals);

    if (!isAdmin) {

        String email = authentication.getName();

        Employee loggedInEmployee = employeeService
                .getEmployeeByEmail(email)
                .orElseThrow(() ->
                        new AccessDeniedException(
                                "Employee profile not found"
                        )
                );

        Set<String> permissions = loggedInEmployee.getPermissions();

        boolean hasEmployeeListPermission =
                permissions != null &&
                permissions.stream().anyMatch(permission -> {
                    String normalized = permission.trim()
                            .replaceAll("/+$", "");

                    return normalized.equals("/employee-list")
                            || normalized.equals("employee-list")
                            || normalized.equals("/admin/employee-list");
                });

        if (!hasEmployeeListPermission) {
            throw new AccessDeniedException(
                    "You do not have permission to view the employee list"
            );
        }
    }

    return ResponseEntity.ok(employeeService.getAllEmployees());
}
    // =========================================
    // GET EMPLOYEE BY NUMERIC ID
    // =========================================

    @GetMapping("/{id:\\d+}")
    public ResponseEntity<Employee> getEmployeeById(
            @PathVariable Integer id) {

        return employeeService.getEmployeeById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // =========================================
    // CREATE EMPLOYEE
    // =========================================

    @PostMapping
    public ResponseEntity<Employee> createEmployee(
        
            @RequestBody Employee employee) {

                System.out.println("========== EMPLOYEE CREATE CONTROLLER REACHED ==========");
        Employee savedEmployee = employeeService.saveEmployee(employee);

        return new ResponseEntity<>(savedEmployee, HttpStatus.CREATED);
    }

    // =========================================
    // UPDATE EMPLOYEE
    // =========================================

    @PutMapping("/{id}")
    public ResponseEntity<Employee> updateEmployee(
            @PathVariable Integer id,
            @RequestBody Employee employee) {

        try {
            Employee updatedEmployee =
                    employeeService.updateEmployee(id, employee);

            return ResponseEntity.ok(updatedEmployee);

        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // =========================================
// UPDATE EMPLOYEE ACCOUNT STATUS
// =========================================
@PutMapping("/{id}/account-status")
public ResponseEntity<Employee> updateEmployeeAccountStatus(
        @PathVariable Integer id,
        @RequestBody Employee employee
) {
    try {
        Employee updatedEmployee =
                employeeService.updateEmployeeAccountStatus(
                        id,
                        employee.getAccountStatus()
                );

        return ResponseEntity.ok(updatedEmployee);

    } catch (IllegalArgumentException e) {
        return ResponseEntity.badRequest().build();

    } catch (RuntimeException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
    }
}


// =========================================
// UPDATE EMPLOYEE PAGE PERMISSIONS
// =========================================

@PutMapping("/{id}/permissions")
public ResponseEntity<Employee> updateEmployeePermissions(
        @PathVariable Integer id,
        @RequestBody Set<String> permissions
) {
    try {
        Employee updatedEmployee =
                employeeService.updateEmployeePermissions(
                        id,
                        permissions
                );

        return ResponseEntity.ok(updatedEmployee);

    } catch (RuntimeException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
    }
}
  // =========================================
    // DELETE EMPLOYEE
    // =========================================

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteEmployee(
            @PathVariable Integer id) {

        try {
            employeeService.deleteEmployee(id);

            return ResponseEntity.ok("Employee deleted successfully");

        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(e.getMessage());
        }
    }
}
