package com.certed.trainerbackend.controller;

import com.certed.trainerbackend.dto.DepartmentRequest;
import com.certed.trainerbackend.entity.Department;
import com.certed.trainerbackend.entity.DepartmentStatus;
import com.certed.trainerbackend.service.DepartmentService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/departments")
@CrossOrigin(origins = "*")
public class DepartmentController {

    private final DepartmentService departmentService;

    public DepartmentController(
            DepartmentService departmentService) {

        this.departmentService = departmentService;
    }

    // =========================
    // CREATE
    // =========================

    @PostMapping
    public ResponseEntity<?> createDepartment(
            @RequestBody DepartmentRequest request) {

        try {

            Department department =
                    departmentService.createDepartment(request);

            return new ResponseEntity<>(
                    department,
                    HttpStatus.CREATED
            );

        } catch (RuntimeException e) {

            return ResponseEntity
                    .badRequest()
                    .body(e.getMessage());
        }
    }

    // =========================
    // GET ALL
    // =========================

    @GetMapping
    public ResponseEntity<List<Department>> getAllDepartments() {

        return ResponseEntity.ok(
                departmentService.getAllDepartments()
        );
    }

    // =========================
    // GET BY ID
    // =========================

    @GetMapping("/{id}")
    public ResponseEntity<?> getDepartmentById(
            @PathVariable Integer id) {

        try {

            return ResponseEntity.ok(
                    departmentService.getDepartmentById(id)
            );

        } catch (RuntimeException e) {

            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(e.getMessage());
        }
    }

    // =========================
    // GET BY STATUS
    // =========================

    @GetMapping("/status/{status}")
    public ResponseEntity<List<Department>> getByStatus(
            @PathVariable DepartmentStatus status) {

        List<Department> departments =
                departmentService
                        .getAllDepartments()
                        .stream()
                        .filter(d -> d.getStatus() == status)
                        .toList();

        return ResponseEntity.ok(departments);
    }

    // =========================
    // UPDATE
    // =========================

    @PutMapping("/{id}")
    public ResponseEntity<?> updateDepartment(
            @PathVariable Integer id,
            @RequestBody DepartmentRequest request) {

        try {

            Department department =
                    departmentService.updateDepartment(
                            id,
                            request
                    );

            return ResponseEntity.ok(department);

        } catch (RuntimeException e) {

            return ResponseEntity
                    .badRequest()
                    .body(e.getMessage());
        }
    }

    // =========================
    // DELETE
    // =========================

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteDepartment(
            @PathVariable Integer id) {

        try {

            departmentService.deleteDepartment(id);

            return ResponseEntity.ok(
                    "Department deleted successfully"
            );

        } catch (RuntimeException e) {

            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(e.getMessage());
        }
    }
}