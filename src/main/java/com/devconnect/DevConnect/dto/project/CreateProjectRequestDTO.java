package com.devconnect.DevConnect.dto.project;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

import java.util.List;

/**
 * Request body for POST /api/v1/projects.
 * The owner is referenced by id and resolved through DeveloperRepository.
 * id and createdAt are server-controlled.
 */
public class CreateProjectRequestDTO {
    @NotBlank @Size(max = 200)
    private String projectTitle;
    @NotBlank @Size(max = 255)
    private String description;
    /** Skill names, e.g. ["Java", "PostgreSQL"]. Unknown names are created as new skills. */
    private List<String> techStack;
    @NotNull @Positive
    private Long ownerId;
    @URL
    private String githubUrl;

    public String getProjectTitle() { return projectTitle; }
    public void setProjectTitle(String projectTitle) { this.projectTitle = projectTitle; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public List<String> getTechStack() { return techStack; }
    public void setTechStack(List<String> techStack) { this.techStack = techStack; }
    public Long getOwnerId() { return ownerId; }
    public void setOwnerId(Long ownerId) { this.ownerId = ownerId; }
    public String getGithubUrl() { return githubUrl; }
    public void setGithubUrl(String githubUrl) { this.githubUrl = githubUrl; }
}
