package com.devconnect.DevConnect.dto.project;

import java.util.List;

/**
 * Request body for PUT /api/v1/projects/{id} (full replacement).
 * Required: projectTitle, description, ownerId.
 * githubUrl left out is set to null; techStack left out becomes an empty list.
 * projectId and createdAt cannot be changed.
 */
public class UpdateProjectRequestDTO {
    private String projectTitle;
    private String description;
    private String githubUrl;
    private Long ownerId;
    private List<String> techStack;

    public UpdateProjectRequestDTO() {}

    public String getProjectTitle() {
        return projectTitle;
    }

    public void setProjectTitle(String projectTitle) {
        this.projectTitle = projectTitle;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }

    public List<String> getTechStack() {
        return techStack;
    }

    public void setTechStack(List<String> techStack) {
        this.techStack = techStack;
    }
}
