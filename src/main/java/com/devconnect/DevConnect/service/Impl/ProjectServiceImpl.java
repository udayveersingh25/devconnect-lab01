package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;
import com.devconnect.DevConnect.exception.BadRequestException;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;
import com.devconnect.DevConnect.service.SkillService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final SkillService skillService;

    public ProjectServiceImpl(ProjectRepository projectRepository,
                              DeveloperRepository developerRepository,
                              SkillService skillService) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.skillService = skillService;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getAllProjects() {
        return toResponses(projectRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponseDTO getProjectById(Long id) {
        return ProjectResponseDTO.from(findProject(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsBySkill(String skill) {
        return toResponses(projectRepository.findBySkillName(skill));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsByDeveloperId(Long id) {
        // Unknown developer → 404; known developer without projects → empty list
        if (!developerRepository.existsById(id)) {
            throw new ResourceNotFoundException("Developer", "id", id);
        }
        return toResponses(projectRepository.findByDeveloperId(id));
    }

    @Override
    @Transactional
    public ProjectResponseDTO createProject(CreateProjectRequestDTO request) {
        requireText(request.getProjectTitle(), "projectTitle");
        requireText(request.getDescription(), "description");
        Developer owner = findOwner(request.getOwnerId());

        if (projectRepository.existsByProjectTitleIgnoreCaseAndOwner_DeveloperId(
                request.getProjectTitle(), owner.getDeveloperId())) {
            throw new DuplicateResourceException("This owner already has a project with this title");
        }

        Project project = new Project();
        project.setProjectTitle(request.getProjectTitle());
        project.setDescription(request.getDescription());
        project.setGithubUrl(request.getGithubUrl());
        project.setOwner(owner);
        project.setTechStack(skillService.resolveSkills(request.getTechStack()));

        return ProjectResponseDTO.from(projectRepository.save(project));
    }

    @Override
    @Transactional
    public ProjectResponseDTO replaceProject(Long id, UpdateProjectRequestDTO request) {
        Project project = findProject(id);

        requireText(request.getProjectTitle(), "projectTitle");
        requireText(request.getDescription(), "description");
        Developer owner = findOwner(request.getOwnerId());
        checkUniqueTitle(request.getProjectTitle(), owner.getDeveloperId(), id);

        // PUT replaces every client-editable field; projectId and createdAt are kept
        project.setProjectTitle(request.getProjectTitle());
        project.setDescription(request.getDescription());
        project.setGithubUrl(request.getGithubUrl());
        project.setOwner(owner);
        project.setTechStack(skillService.resolveSkills(request.getTechStack()));

        return ProjectResponseDTO.from(projectRepository.save(project));
    }

    @Override
    @Transactional
    public ProjectResponseDTO updateProject(Long id, PatchProjectRequestDTO request) {
        Project project = findProject(id);

        // PATCH: only fields sent with a non-null value are applied
        Developer owner = request.getOwnerId() != null ? findOwner(request.getOwnerId()) : project.getOwner();
        String title = request.getProjectTitle() != null ? request.getProjectTitle() : project.getProjectTitle();
        checkUniqueTitle(title, owner.getDeveloperId(), id);

        project.setProjectTitle(title);
        project.setOwner(owner);
        if (request.getDescription() != null) project.setDescription(request.getDescription());
        if (request.getGithubUrl() != null) project.setGithubUrl(request.getGithubUrl());
        if (request.getTechStack() != null) project.setTechStack(skillService.resolveSkills(request.getTechStack()));

        return ProjectResponseDTO.from(projectRepository.save(project));
    }


    // ─── Helpers ──────────────────────────────────────────────────

    private Project findProject(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project", "id", id));
    }

    /** Resolves the owner id through the repository before assigning the relationship. */
    private Developer findOwner(Long ownerId) {
        if (ownerId == null) {
            throw new BadRequestException("ownerId is required");
        }
        return developerRepository.findById(ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Developer", "id", ownerId));
    }

    private void checkUniqueTitle(String title, Long ownerId, Long projectId) {
        if (projectRepository.existsByProjectTitleIgnoreCaseAndOwner_DeveloperIdAndProjectIdNot(
                title, ownerId, projectId)) {
            throw new DuplicateResourceException("This owner already has a project with this title");
        }
    }

    private void requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new BadRequestException(field + " is required");
        }
    }

    private List<ProjectResponseDTO> toResponses(List<Project> projects) {
        return projects.stream().map(ProjectResponseDTO::from).toList();
    }
}
