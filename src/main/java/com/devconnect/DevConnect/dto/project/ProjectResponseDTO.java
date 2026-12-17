package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Response body for every project endpoint (single object or list element).
 * The owner is a bounded summary {id, name}; skills are flattened to names.
 * Members are not exposed, which avoids recursive entity graphs.
 */
public class ProjectResponseDTO {

    private Long id;
    private String projectTitle;
    private String description;
    private String githubUrl;
    private DeveloperSummaryDTO owner;
    private List<String> techStack;
    private LocalDateTime createdAt;

    public ProjectResponseDTO() {}

    public static ProjectResponseDTO from(Project project) {
        ProjectResponseDTO response = new ProjectResponseDTO();
        response.id = project.getProjectId();
        response.projectTitle = project.getProjectTitle();
        response.description = project.getDescription();
        response.githubUrl = project.getGithubUrl();

        Developer owner = project.getOwner();
        if (owner != null) {
            DeveloperSummaryDTO summary = new DeveloperSummaryDTO();
            summary.setId(owner.getDeveloperId());
            summary.setName(owner.getName());
            response.owner = summary;
        }

        if (project.getTechStack() != null) {
            response.techStack = project.getTechStack()
                    .stream()
                    .map(skill -> skill.getName())
                    .sorted()
                    .collect(Collectors.toList());
        } else {
            response.techStack = List.of();
        }

        response.createdAt = project.getCreatedAt();
        return response;
    }

    public Long getId() {
        return id;
    }

    public String getProjectTitle() {
        return projectTitle;
    }

    public String getDescription() {
        return description;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public DeveloperSummaryDTO getOwner() {
        return owner;
    }

    public List<String> getTechStack() {
        return techStack;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
