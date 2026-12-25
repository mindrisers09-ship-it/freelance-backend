package com.certed.trainerbackend.service;

import com.certed.trainerbackend.dto.FreelanceProjectRequestDTO;
import com.certed.trainerbackend.entity.FreelanceProject;
import com.certed.trainerbackend.repository.FreelanceProjectRepository;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FreelanceProjectService {

    private final FreelanceProjectRepository repository;
    private final ObjectMapper objectMapper;


    public FreelanceProjectService(
            FreelanceProjectRepository repository,
            ObjectMapper objectMapper) {

        this.repository = repository;
        this.objectMapper = objectMapper;
    }


    // ==========================================
    // CREATE PROJECT
    // ==========================================

    public FreelanceProject createProject(
            FreelanceProjectRequestDTO dto) {

        FreelanceProject project =
                new FreelanceProject();

        project.setProjectTitle(
                dto.getProjectTitle());

        project.setCategory(
                dto.getCategory());

        project.setProjectType(
                dto.getProjectType());

        project.setProjectDescription(
                dto.getProjectDescription());


        // ======================================
        // SKILLS ARRAY -> JSON STRING
        // ======================================

        if (dto.getSkills() != null) {

            try {

                project.setSkills(
                        objectMapper.writeValueAsString(
                                dto.getSkills()
                        )
                );

            } catch (JsonProcessingException e) {

                throw new RuntimeException(
                        "Unable to process skills",
                        e
                );
            }
        }


        project.setLocationType(
                dto.getLocationType());

        project.setLocation(
                dto.getLocation());

        project.setExperienceRequired(
                dto.getExperienceRequired());

        project.setBudgetType(
                dto.getBudgetType());

        project.setBudgetMin(
                dto.getBudgetMin());

        project.setBudgetMax(
                dto.getBudgetMax());

        project.setPaymentType(
                dto.getPaymentType());

        project.setDuration(
                dto.getDuration());

        project.setStartDate(
                dto.getStartDate());

        project.setWorkingHours(
                dto.getWorkingHours());

        project.setVacancies(
                dto.getVacancies());

        project.setDeadline(
                dto.getDeadline());

        project.setRequirements(
                dto.getRequirements());

        project.setDeliverables(
                dto.getDeliverables());

        project.setPreferredCommunication(
                dto.getPreferredCommunication());

        project.setAdditionalNotes(
                dto.getAdditionalNotes());

        project.setStatus("PENDING");


        return repository.save(project);
    }


    // ==========================================
    // GET ALL
    // ==========================================

    public List<FreelanceProject> getAllProjects() {

        return repository.findAll();
    }


    // ==========================================
    // GET BY ID
    // ==========================================

    public FreelanceProject getProjectById(Long id) {

        return repository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Freelance project not found with id: "
                                        + id
                        )
                );
    }


    // ==========================================
    // GET ACTIVE / STATUS
    // ==========================================

    public List<FreelanceProject> getProjectsByStatus(
            String status) {

        return repository.findByStatus(status);
    }


    // ==========================================
    // DELETE
    // ==========================================

    public void deleteProject(Long id) {

        if (!repository.existsById(id)) {

            throw new RuntimeException(
                    "Project not found with id: " + id
            );
        }

        repository.deleteById(id);
    }
}