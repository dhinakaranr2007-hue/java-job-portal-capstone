package com.capstone.jobportal.controller;

import com.capstone.jobportal.exception.ResourceNotFoundException;
import com.capstone.jobportal.model.Job;
import com.capstone.jobportal.repository.JobRepository;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/jobs")
@CrossOrigin(origins = "*")
public class JobController {
    private final JobRepository repo;
    public JobController(JobRepository repo) { this.repo = repo; }

    @GetMapping public List<Job> all(@RequestParam(required = false) String search) {
        return (search == null || search.isBlank()) ? repo.findAll()
            : repo.findByTitleContainingIgnoreCaseOrCompanyContainingIgnoreCase(search, search);
    }
    @GetMapping("/{id}") public Job one(@PathVariable Long id) {
        return repo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Job not found: " + id));
    }
    @PostMapping public ResponseEntity<Job> create(@Valid @RequestBody Job job) {
        job.setPostedDate(java.time.LocalDate.now());
        return ResponseEntity.status(HttpStatus.CREATED).body(repo.save(job));
    }
    @PutMapping("/{id}") public Job update(@PathVariable Long id, @Valid @RequestBody Job input) {
        Job job = one(id);
        job.setTitle(input.getTitle()); job.setCompany(input.getCompany());
        job.setLocation(input.getLocation()); job.setDescription(input.getDescription());
        job.setEmploymentType(input.getEmploymentType()); job.setSalaryRange(input.getSalaryRange());
        return repo.save(job);
    }
    @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable Long id) {
        repo.delete(one(id)); return ResponseEntity.noContent().build();
    }
}
