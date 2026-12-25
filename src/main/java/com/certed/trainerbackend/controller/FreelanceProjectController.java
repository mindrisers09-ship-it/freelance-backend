package com.certed.trainerbackend.controller;

import com.certed.trainerbackend.dto.FreelanceProjectRequestDTO;
import com.certed.trainerbackend.entity.FreelanceProject;
import com.certed.trainerbackend.service.FreelanceProjectService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/freelance/projects")
@CrossOrigin(origins = "*")
public class FreelanceProjectController {

    private final FreelanceProjectService service;


    public FreelanceProjectController(
            FreelanceProjectService service) {

        this.service = service;
    }


    // ==========================================
    // CREATE PROJECT
    // POST
    // ==========================================

    @PostMapping
    public ResponseEntity<FreelanceProject> createProject(
            @RequestBody FreelanceProjectRequestDTO dto) {

        FreelanceProject savedProject =
                service.createProject(dto);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(savedProject);
    }


    // ==========================================
    // GET ALL PROJECTS
    // GET
    // ==========================================

    @GetMapping
    public ResponseEntity<List<FreelanceProject>>
    getAllProjects() {

        return ResponseEntity.ok(
                service.getAllProjects()
        );
    }


    // ==========================================
    // GET PROJECT BY ID
    // ==========================================

    @GetMapping("/{id}")
    public ResponseEntity<FreelanceProject>
    getProjectById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                service.getProjectById(id)
        );
    }


    // ==========================================
    // GET PROJECTS BY STATUS
    // Example:
    // /api/freelance/projects/status/PENDING
    // ==========================================

    @GetMapping("/status/{status}")
    public ResponseEntity<List<FreelanceProject>>
    getProjectsByStatus(
            @PathVariable String status) {

        return ResponseEntity.ok(
                service.getProjectsByStatus(status)
        );
    }


    // ==========================================
    // DELETE
    // ==========================================

    @DeleteMapping("/{id}")
    public ResponseEntity<String>
    deleteProject(
            @PathVariable Long id) {

        service.deleteProject(id);

        return ResponseEntity.ok(
                "Freelance project deleted successfully"
        );
    }
}