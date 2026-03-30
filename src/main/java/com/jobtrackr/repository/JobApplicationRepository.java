// =====================================================================
// JobApplicationRepository.java - Data Access Layer for Job Applications
// =====================================================================
// This repository gives us free CRUD operations for JobApplication.
// We also define a custom method to find all jobs belonging to a
// specific user (so each user only sees THEIR applications).
// =====================================================================

package com.jobtrackr.repository;

import com.jobtrackr.model.JobApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface JobApplicationRepository extends JpaRepository<JobApplication, Long> {

    // Find ALL job applications that belong to a specific user.
    // Spring generates: SELECT * FROM job_applications WHERE user_id = ?
    List<JobApplication> findByUserId(Long userId);
}
