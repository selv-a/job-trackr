// =====================================================================
// JobApplicationController.java - REST API for Job Applications
// =====================================================================
// This controller handles all HTTP requests related to job applications.
// All routes are protected — the userId is passed as a query param
// so the service can scope data to the correct user.
//
// Base URL: /api/jobs
// =====================================================================

package com.jobtrackr.controller;

import com.jobtrackr.model.JobApplication;
import com.jobtrackr.service.JobApplicationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/jobs")
@CrossOrigin(origins = "*")  // Allow requests from the frontend
public class JobApplicationController {

    @Autowired
    private JobApplicationService jobApplicationService;

    // ---------------------------------------------------------------
    // GET /api/jobs?userId=1
    // Returns all job applications for the given user.
    // Frontend calls this on page load to show the dashboard.
    // ---------------------------------------------------------------
    @GetMapping
    public ResponseEntity<List<JobApplication>> getApplications(@RequestParam Long userId) {
        List<JobApplication> apps = jobApplicationService.getApplicationsByUser(userId);
        return ResponseEntity.ok(apps);
    }

    // ---------------------------------------------------------------
    // POST /api/jobs?userId=1
    // Creates a new job application for the given user.
    // Request body: JobApplication JSON object
    // ---------------------------------------------------------------
    @PostMapping
    public ResponseEntity<JobApplication> addApplication(
            @RequestParam Long userId,
            @RequestBody JobApplication application) {
        JobApplication saved = jobApplicationService.addApplication(userId, application);
        return ResponseEntity.ok(saved);
    }

    // ---------------------------------------------------------------
    // PUT /api/jobs/{id}?userId=1
    // Updates an existing job application by its ID.
    // ---------------------------------------------------------------
    @PutMapping("/{id}")
    public ResponseEntity<?> updateApplication(
            @PathVariable Long id,
            @RequestParam Long userId,
            @RequestBody JobApplication application) {
        try {
            JobApplication updated = jobApplicationService.updateApplication(id, userId, application);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // ---------------------------------------------------------------
    // DELETE /api/jobs/{id}?userId=1
    // Deletes a job application by its ID.
    // ---------------------------------------------------------------
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteApplication(
            @PathVariable Long id,
            @RequestParam Long userId) {
        try {
            jobApplicationService.deleteApplication(id, userId);
            return ResponseEntity.ok("Application deleted successfully.");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
