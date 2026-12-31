package com.capstone.jobportal.controller;

import com.capstone.jobportal.exception.ResourceNotFoundException;
import com.capstone.jobportal.model.*;
import com.capstone.jobportal.repository.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/applications")
@CrossOrigin(origins = "*")
public class ApplicationController {
    private final ApplicationRepository applications;
    private final CandidateRepository candidates;
    private final JobRepository jobs;
    public ApplicationController(ApplicationRepository applications, CandidateRepository candidates, JobRepository jobs) {
        this.applications = applications; this.candidates = candidates; this.jobs = jobs;
    }
    @GetMapping public List<JobApplication> all() { return applications.findAll(); }
    @GetMapping("/{id}") public JobApplication one(@PathVariable Long id) {
        return applications.findById(id).orElseThrow(() -> new ResourceNotFoundException("Application not found: " + id));
    }
    @GetMapping("/candidate/{candidateId}") public List<JobApplication> byCandidate(@PathVariable Long candidateId) {
        if (!candidates.existsById(candidateId)) throw new ResourceNotFoundException("Candidate not found: " + candidateId);
        return applications.findByCandidateId(candidateId);
    }
    @GetMapping("/job/{jobId}") public List<JobApplication> byJob(@PathVariable Long jobId) {
        if (!jobs.existsById(jobId)) throw new ResourceNotFoundException("Job not found: " + jobId);
        return applications.findByJobId(jobId);
    }
    @PostMapping public ResponseEntity<JobApplication> apply(@RequestBody Map<String,Long> request) {
        Long candidateId = request.get("candidateId"), jobId = request.get("jobId");
        if (candidateId == null || jobId == null) throw new IllegalArgumentException("candidateId and jobId are required");
        Candidate candidate = candidates.findById(candidateId)
            .orElseThrow(() -> new ResourceNotFoundException("Candidate not found: " + candidateId));
        Job job = jobs.findById(jobId).orElseThrow(() -> new ResourceNotFoundException("Job not found: " + jobId));
        if (applications.existsByCandidateIdAndJobId(candidateId, jobId))
            throw new IllegalArgumentException("Candidate has already applied for this job");
        JobApplication app = new JobApplication(); app.setCandidate(candidate); app.setJob(job);
        return ResponseEntity.status(HttpStatus.CREATED).body(applications.save(app));
    }
    @PatchMapping("/{id}/status") public JobApplication updateStatus(@PathVariable Long id, @RequestBody Map<String,String> body) {
        String status = body.get("status");
        if (status == null || !List.of("APPLIED","UNDER_REVIEW","SHORTLISTED","REJECTED","HIRED").contains(status.toUpperCase()))
            throw new IllegalArgumentException("Status must be APPLIED, UNDER_REVIEW, SHORTLISTED, REJECTED or HIRED");
        JobApplication app = one(id); app.setStatus(status.toUpperCase()); return applications.save(app);
    }
    @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable Long id) {
        applications.delete(one(id)); return ResponseEntity.noContent().build();
    }
}
