package com.devconnect.DevConnect.dto.project;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

import java.util.List;

/**
 * Request body for PATCH /api/v1/projects/{id} (partial update).
 *
 * Every field is optional. A field that is omitted OR sent as explicit null is left
 * unchanged. A non-null techStack replaces the whole tech stack ([] clears it).
 */
public class PatchProjectRequestDTO {
    @Size(min = 1, max = 200)
    private String projectTitle;
    @Size(min = 1, max = 255)
    private String description;
    private List<String> techStack;
    @Positive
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
