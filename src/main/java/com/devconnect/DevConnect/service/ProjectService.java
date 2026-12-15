package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.ReplaceProjectRequestDTO;

import java.util.List;

/**
 * Project use cases. Missing projects/owners raise ResourceNotFoundException (404) and a
 * duplicate title for the same owner raises DuplicateResourceException (409).
 */
public interface ProjectService {

    List<ProjectResponseDTO> getAllProjects();

    ProjectResponseDTO getProjectById(Long id);

    List<ProjectResponseDTO> getProjectsBySkill(String skill);

    List<ProjectResponseDTO> getProjectsByDeveloperId(Long developerId);

    ProjectResponseDTO createProject(CreateProjectRequestDTO request);

    ProjectResponseDTO replaceProject(Long id, ReplaceProjectRequestDTO request);

    ProjectResponseDTO updateProject(Long id, PatchProjectRequestDTO request);
}
