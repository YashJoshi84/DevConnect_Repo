package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.dto.developer.DeveloperSummaryDTO;
import com.devconnect.DevConnect.model.Project;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Response body for project endpoints. Related records are flattened:
 * techStack as skill names, owner as a bounded {id, name} summary.
 */
public class ProjectResponseDTO {
    private Long id;
    private String projectTitle;
    private String description;
    private List<String> techStack;
    private DeveloperSummaryDTO owner;
    private String githubUrl;
    private int memberCount;
    private LocalDateTime createdAt;

    public static ProjectResponseDTO from(Project project) {
        ProjectResponseDTO dto = new ProjectResponseDTO();
        dto.id = project.getProjectId();
        dto.projectTitle = project.getProjectTitle();
        dto.description = project.getDescription();
        dto.techStack = project.getTechStack() == null ? List.of() : project.getTechStack().stream()
                .map(skill -> skill.getName()).sorted().toList();
        dto.owner = project.getOwner() == null ? null : DeveloperSummaryDTO.from(project.getOwner());
        dto.githubUrl = project.getGithubUrl();
        dto.memberCount = project.getMembers() == null ? 0 : project.getMembers().size();
        dto.createdAt = project.getCreatedAt();
        return dto;
    }

    public Long getId() { return id; }
    public String getProjectTitle() { return projectTitle; }
    public String getDescription() { return description; }
    public List<String> getTechStack() { return techStack; }
    public DeveloperSummaryDTO getOwner() { return owner; }
    public String getGithubUrl() { return githubUrl; }
    public int getMemberCount() { return memberCount; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
