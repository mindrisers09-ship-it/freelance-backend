
package com.certed.trainerbackend.controller;

import com.certed.trainerbackend.entity.Employee;
import com.certed.trainerbackend.repository.EmployeeRepository;
import com.certed.trainerbackend.service.AdminDashboardService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin/dashboard")
@CrossOrigin(origins = "http://localhost:3000")
public class AdminDashboardController {

    private final AdminDashboardService dashboardService;
    private final EmployeeRepository employeeRepository;

    public AdminDashboardController(
            AdminDashboardService dashboardService,
            EmployeeRepository employeeRepository
    ) {
        this.dashboardService = dashboardService;
        this.employeeRepository = employeeRepository;
    }

    @GetMapping("/summary")
    public ResponseEntity<Map<String, Long>> getDashboardSummary(
            Authentication authentication
    ) {

        // Admin has unrestricted dashboard access
        boolean isAdmin = authentication.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN")
                );

        if (isAdmin) {
            Map<String, Long> summary =
                    dashboardService.getDashboardSummary();

            return ResponseEntity.ok(summary);
        }

        // Employee must have the Dashboard permission
        boolean isEmployee = authentication.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_EMPLOYEE")
                );

        if (isEmployee) {

            String email = authentication.getName().trim();

            Employee employee = employeeRepository
                    .findByEmailIgnoreCase(email)
                    .orElse(null);

            if (employee != null
        && employee.getPermissions() != null
        && employee.getPermissions().contains("/admin/dashboard")) {

                Map<String, Long> summary =
                        dashboardService.getDashboardSummary();

                return ResponseEntity.ok(summary);
            }
        }

        return ResponseEntity
                .status(HttpStatus.FORBIDDEN)
                .build();
    }
}
