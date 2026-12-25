
package com.certed.trainerbackend.service;

import com.certed.trainerbackend.entity.TrainingRequirement;
import com.certed.trainerbackend.repository.TrainingRequirementRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

@Service
public class TrainingRequirementService {

    private final TrainingRequirementRepository repository;

    public TrainingRequirementService(
            TrainingRequirementRepository repository) {
        this.repository = repository;
    }

    public TrainingRequirement create(
            TrainingRequirement requirement,
            MultipartFile tocFile) throws IOException {

        if (tocFile != null && !tocFile.isEmpty()) {
            String originalName = tocFile.getOriginalFilename();
            String extension = "";

            if (originalName != null && originalName.lastIndexOf(".") >= 0) {
                extension = originalName.substring(
                        originalName.lastIndexOf(".")).toLowerCase();
            }

            if (!List.of(".pdf", ".doc", ".docx").contains(extension)) {
                throw new IllegalArgumentException(
                        "Only PDF, DOC, and DOCX files are allowed.");
            }

            if (tocFile.getSize() > 10 * 1024 * 1024) {
                throw new IllegalArgumentException(
                        "The TOC file must be 10 MB or smaller.");
            }

            Path uploadDir = Paths.get("uploads", "training-toc")
                    .toAbsolutePath().normalize();

            Files.createDirectories(uploadDir);

            String storedName = UUID.randomUUID() + extension;
            Path destination = uploadDir.resolve(storedName).normalize();

            if (!destination.startsWith(uploadDir)) {
                throw new IllegalArgumentException("Invalid file name.");
            }

            tocFile.transferTo(destination);
            requirement.setTocFileName(storedName);
        }

        requirement.setStatus("PENDING");
        return repository.save(requirement);
    }

    public List<TrainingRequirement> findAll() {
        return repository.findAll();
    }


    public List<TrainingRequirement> findApproved() {
    return repository.findByStatusIgnoreCase("APPROVED");
}
    public TrainingRequirement findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Training requirement not found: " + id));
    }
}
