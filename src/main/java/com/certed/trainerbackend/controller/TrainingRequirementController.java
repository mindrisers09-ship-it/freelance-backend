
package com.certed.trainerbackend.controller;

import com.certed.trainerbackend.entity.Employee;
import com.certed.trainerbackend.entity.TrainingRequirement;
import com.certed.trainerbackend.service.EmployeeService;
import com.certed.trainerbackend.service.TrainingRequirementService;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/training-requirements")
@CrossOrigin(origins = {
        "http://localhost:3000",
        "http://localhost:5173",
        "https://freelance.certedtechnologies.com"
})
public class TrainingRequirementController {

   private static final String REQUIRED_PERMISSION =
        "/training-opportunities";

    private final TrainingRequirementService service;
    private final EmployeeService employeeService;

    public TrainingRequirementController(
            TrainingRequirementService service,
            EmployeeService employeeService) {

        this.service = service;
        this.employeeService = employeeService;
    }

    private void checkViewPermission(Authentication authentication) {

        if (authentication == null
                || !authentication.isAuthenticated()) {
            throw new AccessDeniedException("Authentication required.");
        }

        boolean isAdmin = authentication.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN"));

        if (isAdmin) {
            return;
        }

        Employee employee = employeeService
                .getEmployeeByEmail(authentication.getName())
                .orElse(null);

        if (employee == null
                || employee.getPermissions() == null
                || !employee.getPermissions()
                        .contains(REQUIRED_PERMISSION)) {

            throw new AccessDeniedException(
                    "You do not have permission to view training requirements.");
        }
    }

    @PostMapping(consumes = "multipart/form-data")
    public ResponseEntity<?> create(
            @RequestParam String companyName,
            @RequestParam String contactPerson,
            @RequestParam String email,
            @RequestParam String phone,
            @RequestParam String trainingTitle,
            @RequestParam String skills,
            @RequestParam String location,
            @RequestParam String mode,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate startDate,
            @RequestParam String duration,
            @RequestParam String trainerExperience,
            @RequestParam(required = false) Double budget,
            @RequestParam String budgetType,
            @RequestParam String tfa,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) MultipartFile tocFile) {

        try {
            TrainingRequirement requirement = new TrainingRequirement();
            requirement.setCompanyName(companyName);
            requirement.setContactPerson(contactPerson);
            requirement.setEmail(email);
            requirement.setPhone(phone);
            requirement.setTrainingTitle(trainingTitle);
            requirement.setSkills(skills);
            requirement.setLocation(location);
            requirement.setMode(mode);
            requirement.setStartDate(startDate);
            requirement.setDuration(duration);
            requirement.setTrainerExperience(trainerExperience);
            requirement.setBudget(budget);
            requirement.setBudgetType(budgetType);
            requirement.setTfa(tfa);
            requirement.setDescription(description);

            TrainingRequirement saved =
                    service.create(requirement, tocFile);

            return ResponseEntity.status(HttpStatus.CREATED).body(saved);

        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", ex.getMessage()));

        } catch (IOException ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Unable to save the TOC file."));
        }
    }

    @GetMapping
    public ResponseEntity<List<TrainingRequirement>> getAll(
            Authentication authentication) {

        checkViewPermission(authentication);

        return ResponseEntity.ok(service.findApproved());
    }

    @GetMapping("/{id}")
    public TrainingRequirement getById(@PathVariable Long id) {
        return service.findById(id);
    }
}
