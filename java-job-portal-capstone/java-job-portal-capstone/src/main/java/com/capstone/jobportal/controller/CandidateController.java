package com.capstone.jobportal.controller;

import com.capstone.jobportal.exception.ResourceNotFoundException;
import com.capstone.jobportal.model.Candidate;
import com.capstone.jobportal.repository.CandidateRepository;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/candidates")
@CrossOrigin(origins = "*")
public class CandidateController {
    private final CandidateRepository repo;
    public CandidateController(CandidateRepository repo) { this.repo = repo; }
    @GetMapping public List<Candidate> all() { return repo.findAll(); }
    @GetMapping("/{id}") public Candidate one(@PathVariable Long id) {
        return repo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Candidate not found: " + id));
    }
    @PostMapping public ResponseEntity<Candidate> create(@Valid @RequestBody Candidate candidate) {
        if (repo.existsByEmail(candidate.getEmail())) throw new IllegalArgumentException("Email already registered");
        return ResponseEntity.status(HttpStatus.CREATED).body(repo.save(candidate));
    }
    @PutMapping("/{id}") public Candidate update(@PathVariable Long id, @Valid @RequestBody Candidate input) {
        Candidate c = one(id);
        if (!c.getEmail().equalsIgnoreCase(input.getEmail()) && repo.existsByEmail(input.getEmail()))
            throw new IllegalArgumentException("Email already registered");
        c.setFullName(input.getFullName()); c.setEmail(input.getEmail());
        c.setPhone(input.getPhone()); c.setSkills(input.getSkills()); c.setResumeUrl(input.getResumeUrl());
        return repo.save(c);
    }
    @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable Long id) {
        repo.delete(one(id)); return ResponseEntity.noContent().build();
    }
}
