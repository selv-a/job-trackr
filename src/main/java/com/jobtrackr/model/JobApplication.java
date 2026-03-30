package com.jobtrackr.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
@Table(name = "job_applications")
public class JobApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "company_name", nullable = false)
    private String companyName;

    @Column(name = "role", nullable = false)
    private String role;

    @Column(name = "applied_date")
    private LocalDate appliedDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ApplicationStatus status;

    @Column(name = "interview_date")
    private LocalDate interviewDate;

    @Column(name = "is_flagged_fake")
    private boolean isFlaggedFake = false;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    public enum ApplicationStatus {
        APPLIED,
        UNDER_REVIEW,
        INTERVIEW_SCHEDULED,
        OFFER_RECEIVED,
        REJECTED,
        NOT_SELECTED,
        WITHDRAWN
    }

    public JobApplication() {
    }

    public JobApplication(Long id, String companyName, String role, LocalDate appliedDate, ApplicationStatus status, LocalDate interviewDate, boolean isFlaggedFake, String notes, User user) {
        this.id = id;
        this.companyName = companyName;
        this.role = role;
        this.appliedDate = appliedDate;
        this.status = status;
        this.interviewDate = interviewDate;
        this.isFlaggedFake = isFlaggedFake;
        this.notes = notes;
        this.user = user;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public LocalDate getAppliedDate() {
        return appliedDate;
    }

    public void setAppliedDate(LocalDate appliedDate) {
        this.appliedDate = appliedDate;
    }

    public ApplicationStatus getStatus() {
        return status;
    }

    public void setStatus(ApplicationStatus status) {
        this.status = status;
    }

    public LocalDate getInterviewDate() {
        return interviewDate;
    }

    public void setInterviewDate(LocalDate interviewDate) {
        this.interviewDate = interviewDate;
    }

    public boolean isFlaggedFake() {
        return isFlaggedFake;
    }

    public void setFlaggedFake(boolean flaggedFake) {
        isFlaggedFake = flaggedFake;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }
}
