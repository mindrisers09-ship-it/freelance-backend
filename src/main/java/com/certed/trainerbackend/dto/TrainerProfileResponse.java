package com.certed.trainerbackend.dto;

import java.util.ArrayList;
import java.util.List;

public class TrainerProfileResponse {

    private TrainerProfileTrainerResponse trainer;

    private TrainerDetailsResponse details;

    private List<TrainerEducationResponse> education = new ArrayList<>();

    private List<TrainerExperienceResponse> experience = new ArrayList<>();

    public TrainerProfileTrainerResponse getTrainer() {
        return trainer;
    }

    public void setTrainer(TrainerProfileTrainerResponse trainer) {
        this.trainer = trainer;
    }

    public TrainerDetailsResponse getDetails() {
        return details;
    }

    public void setDetails(TrainerDetailsResponse details) {
        this.details = details;
    }

    public List<TrainerEducationResponse> getEducation() {
        return education;
    }

    public void setEducation(List<TrainerEducationResponse> education) {
        this.education = education;
    }

    public List<TrainerExperienceResponse> getExperience() {
        return experience;
    }

    public void setExperience(List<TrainerExperienceResponse> experience) {
        this.experience = experience;
    }
}