package com.certed.trainerbackend.entity;

public enum NotificationType {

    // =========================
    // TRAINER
    // =========================
    TRAINER_REGISTERED,
    TRAINER_APPROVED,
    TRAINER_REJECTED,

    // =========================
    // PARTNER
    // =========================
    PARTNER_REGISTERED,
    PARTNER_APPROVED,
    PARTNER_REJECTED,
    PARTNER_WELCOME,


    

    // =========================
    // JOB
    // =========================
    JOB_POSTED,
    JOB_APPROVED,
    JOB_REJECTED,
    JOB_INVITE,

    // =========================
    // JOB APPLICATION
    // =========================
    JOB_APPLICATION,
    APPLICATION_SHORTLISTED,
    APPLICATION_REJECTED,
    APPLICATION_SELECTED,

    // =========================
    // INTERVIEW
    // =========================
    INTERVIEW_CREATED,
    INTERVIEW_UPDATED,
    INTERVIEW_CANCELLED
}