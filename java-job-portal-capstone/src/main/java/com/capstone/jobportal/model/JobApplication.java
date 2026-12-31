package com.capstone.jobportal.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "applications", uniqueConstraints =
    @UniqueConstraint(columnNames = {"candidate_id", "job_id"}))
public class JobApplication {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false) @JoinColumn(name = "candidate_id")
    private Candidate candidate;
    @ManyToOne(optional = false) @JoinColumn(name = "job_id")
    private Job job;
    private LocalDate appliedDate = LocalDate.now();
    private String status = "APPLIED";

    public JobApplication() {}
    public Long getId() { return id; }
    public Candidate getCandidate() { return candidate; }
    public void setCandidate(Candidate candidate) { this.candidate = candidate; }
    public Job getJob() { return job; }
    public void setJob(Job job) { this.job = job; }
    public LocalDate getAppliedDate() { return appliedDate; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
