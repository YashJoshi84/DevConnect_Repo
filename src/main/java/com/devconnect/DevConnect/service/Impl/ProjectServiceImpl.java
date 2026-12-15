package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.ReplaceProjectRequestDTO;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final SkillResolver skillResolver;

    public ProjectServiceImpl(ProjectRepository projectRepository,
                              DeveloperRepository developerRepository,
                              SkillResolver skillResolver) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.skillResolver = skillResolver;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getAllProjects() {
        return projectRepository.findAll().stream().map(ProjectResponseDTO::from).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponseDTO getProjectById(Long id) {
        return ProjectResponseDTO.from(findProject(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsBySkill(String skill) {
        return projectRepository.findByTechStackSkillName(skill.trim()).stream()
                .map(ProjectResponseDTO::from).toList();
    }

    /** Projects the developer owns or is a member of. 404 if the developer does not exist. */
    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsByDeveloperId(Long developerId) {
        if (!developerRepository.existsById(developerId)) {
            throw new ResourceNotFoundException("Developer", developerId);
        }
        return projectRepository.findAllByDeveloperId(developerId).stream()
                .map(ProjectResponseDTO::from).toList();
    }

    @Override
    public ProjectResponseDTO createProject(CreateProjectRequestDTO request) {
        Developer owner = findOwner(request.getOwnerId());
        if (projectRepository.existsByOwnerDeveloperIdAndProjectTitleIgnoreCase(
                owner.getDeveloperId(), request.getProjectTitle())) {
            throw duplicateTitle(request.getProjectTitle());
        }

        Project project = new Project();
        project.setProjectTitle(request.getProjectTitle());
        project.setDescription(request.getDescription());
        project.setGithubUrl(request.getGithubUrl());
        project.setOwner(owner);
        project.setTechStack(skillResolver.resolve(request.getTechStack()));

        return ProjectResponseDTO.from(projectRepository.save(project));
    }

    /** PUT: every editable field is overwritten; omitted optional fields become null/empty. */
    @Override
    public ProjectResponseDTO replaceProject(Long id, ReplaceProjectRequestDTO request) {
        Project project = findProject(id);
        Developer owner = findOwner(request.getOwnerId());
        checkUniqueTitle(id, owner.getDeveloperId(), request.getProjectTitle());

        project.setProjectTitle(request.getProjectTitle());
        project.setDescription(request.getDescription());
        project.setGithubUrl(request.getGithubUrl());
        project.setOwner(owner);
        project.setTechStack(skillResolver.resolve(request.getTechStack()));

        return ProjectResponseDTO.from(projectRepository.saveAndFlush(project));
    }

    /** PATCH: only non-null fields are applied; null/omitted fields keep their current value. */
    @Override
    public ProjectResponseDTO updateProject(Long id, PatchProjectRequestDTO request) {
        Project project = findProject(id);
        Developer owner = request.getOwnerId() != null ? findOwner(request.getOwnerId()) : project.getOwner();
        String title = request.getProjectTitle() != null ? request.getProjectTitle() : project.getProjectTitle();
        checkUniqueTitle(id, owner.getDeveloperId(), title);

        if (request.getProjectTitle() != null) project.setProjectTitle(request.getProjectTitle());
        if (request.getDescription() != null) project.setDescription(request.getDescription());
        if (request.getGithubUrl() != null) project.setGithubUrl(request.getGithubUrl());
        if (request.getOwnerId() != null) project.setOwner(owner);
        if (request.getTechStack() != null) project.setTechStack(skillResolver.resolve(request.getTechStack()));

        return ProjectResponseDTO.from(projectRepository.saveAndFlush(project));
    }

    private Project findProject(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project", id));
    }

    private Developer findOwner(Long ownerId) {
        return developerRepository.findById(ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Developer", ownerId));
    }

    private void checkUniqueTitle(Long projectId, Long ownerId, String title) {
        if (projectRepository.existsByOwnerDeveloperIdAndProjectTitleIgnoreCaseAndProjectIdNot(
                ownerId, title, projectId)) {
            throw duplicateTitle(title);
        }
    }

    private DuplicateResourceException duplicateTitle(String title) {
        return new DuplicateResourceException("This owner already has a project titled '" + title + "'");
    }
}
