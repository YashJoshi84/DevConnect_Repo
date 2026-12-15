package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.service.DeveloperService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/developers")
public class DeveloperController {
    private final DeveloperService developerService;

    public DeveloperController(DeveloperService developerService) {
        this.developerService = developerService;
    }

    @PostMapping
    public ResponseEntity<DeveloperResponseDTO> createDeveloper(
            @Valid @RequestBody CreateDeveloperRequestDTO request) {
        DeveloperResponseDTO created = developerService.createDeveloper(request);
        return created == null
                ? ResponseEntity.status(HttpStatus.CONFLICT).build()
                : ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping
    public ResponseEntity<List<DeveloperResponseDTO>> getDevelopers() {
        List<DeveloperResponseDTO> developers = developerService.getAllDevelopers();
        return developers == null || developers.isEmpty()
                ? ResponseEntity.notFound().build()
                : ResponseEntity.ok(developers);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DeveloperResponseDTO> getDeveloperById(@PathVariable Long id) {
        return developerService.getDeveloperById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<DeveloperResponseDTO> replaceDeveloper(
            @PathVariable Long id, @Valid @RequestBody UpdateDeveloperRequestDTO request) {
        DeveloperResponseDTO updated = developerService.replaceDeveloper(id, request);
        return updated == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(updated);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<DeveloperResponseDTO> updateDeveloper(
            @PathVariable Long id, @Valid @RequestBody UpdateDeveloperRequestDTO request) {
        DeveloperResponseDTO updated = developerService.updateDeveloper(id, request);
        return updated == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(updated);
    }

    @GetMapping("/search")
    public ResponseEntity<List<DeveloperResponseDTO>> getDevelopersBySkill(
            @RequestParam String skill) {
        List<DeveloperResponseDTO> developers = developerService.getDevelopersBySkill(skill);
        return developers == null || developers.isEmpty()
                ? ResponseEntity.notFound().build()
                : ResponseEntity.ok(developers);
    }
}
