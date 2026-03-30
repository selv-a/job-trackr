// =====================================================================
// JobApplicationService.java - Business Logic for Job Applications
// =====================================================================
// Handles all CRUD operations for job applications.
// Each operation is "scoped" to the logged-in user — users can only
// see, create, update, or delete THEIR OWN applications.
// =====================================================================

package com.jobtrackr.service;

import com.jobtrackr.model.JobApplication;
import com.jobtrackr.model.User;
import com.jobtrackr.repository.JobApplicationRepository;
import com.jobtrackr.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class JobApplicationService {

    @Autowired
    private JobApplicationRepository jobApplicationRepository;

    @Autowired
    private UserRepository userRepository;

    // ---------------------------------------------------------------
    // Get all job applications for a specific user
    // ---------------------------------------------------------------
    public List<JobApplication> getApplicationsByUser(Long userId) {
        return jobApplicationRepository.findByUserId(userId);
    }

    // ---------------------------------------------------------------
    // Add a new job application for a user
    // ---------------------------------------------------------------
    public JobApplication addApplication(Long userId, JobApplication application) {
        // Find the user who owns this application
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));

        // Link the application to the user
        application.setUser(user);

        // Save to database and return the saved object (with auto-generated id)
        return jobApplicationRepository.save(application);
    }

    // ---------------------------------------------------------------
    // Update an existing job application
    // ---------------------------------------------------------------
    public JobApplication updateApplication(Long appId, Long userId, JobApplication updatedApp) {
        // Fetch the existing application
        JobApplication existing = jobApplicationRepository.findById(appId)
                .orElseThrow(() -> new RuntimeException("Application not found with id: " + appId));

        // Security check: make sure this application belongs to the requesting user
        if (!existing.getUser().getId().equals(userId)) {
            throw new RuntimeException("Access denied: This application does not belong to you.");
        }

        // Update the fields
        existing.setCompanyName(updatedApp.getCompanyName());
        existing.setRole(updatedApp.getRole());
        existing.setAppliedDate(updatedApp.getAppliedDate());
        existing.setStatus(updatedApp.getStatus());
        existing.setInterviewDate(updatedApp.getInterviewDate());
        existing.setFlaggedFake(updatedApp.isFlaggedFake());
        existing.setNotes(updatedApp.getNotes());

        return jobApplicationRepository.save(existing);
    }

    // ---------------------------------------------------------------
    // Delete a job application
    // ---------------------------------------------------------------
    public void deleteApplication(Long appId, Long userId) {
        JobApplication existing = jobApplicationRepository.findById(appId)
                .orElseThrow(() -> new RuntimeException("Application not found with id: " + appId));

        // Security check
        if (!existing.getUser().getId().equals(userId)) {
            throw new RuntimeException("Access denied: This application does not belong to you.");
        }

        jobApplicationRepository.deleteById(appId);
    }
}
