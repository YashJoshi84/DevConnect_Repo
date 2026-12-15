package com.devconnect.DevConnect.dto.developer;

import jakarta.validation.constraints.*;
import org.hibernate.validator.constraints.URL;

import java.util.List;

/**
 * Request body for PUT /api/v1/developers/{id} (full update).
 *
 * PUT replaces the whole editable representation: required fields must be sent, and an
 * omitted optional field (githubUrl, linkedInUrl, skills) is cleared.
 * id, createdAt and updatedAt are server-controlled and cannot be changed.
 */
public class ReplaceDeveloperRequestDTO {

    @NotBlank @Size(min = 2, max = 100)
    private String name;

    @NotBlank @Email @Size(max = 255)
    private String email;

    @NotBlank @Size(min = 8, max = 16)
    @Pattern(regexp = "^\\+[1-9]\\d{6,14}$",
            message = "Phone number must be in valid E.164 international format (e.g., +919876543210)")
    private String phoneNumber;

    @NotBlank @Size(max = 255)
    private String bio;

    @URL
    private String githubUrl;

    @URL
    private String linkedInUrl;

    @NotNull @Min(0) @Max(60)
    private Double yearsOfExperience;

    private List<String> skills;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }
    public String getGithubUrl() { return githubUrl; }
    public void setGithubUrl(String githubUrl) { this.githubUrl = githubUrl; }
    public String getLinkedInUrl() { return linkedInUrl; }
    public void setLinkedInUrl(String linkedInUrl) { this.linkedInUrl = linkedInUrl; }
    public Double getYearsOfExperience() { return yearsOfExperience; }
    public void setYearsOfExperience(Double yearsOfExperience) { this.yearsOfExperience = yearsOfExperience; }
    public List<String> getSkills() { return skills; }
    public void setSkills(List<String> skills) { this.skills = skills; }
}
