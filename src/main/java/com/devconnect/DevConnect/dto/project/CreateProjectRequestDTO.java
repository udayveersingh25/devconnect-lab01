package com.devconnect.DevConnect.dto.project;

import java.util.List;

/**
 * Request body for POST /api/v1/projects.
 * Required: projectTitle, description, ownerId (must be an existing developer).
 * Optional: githubUrl, techStack (skill names; unknown names are created).
 * projectId and createdAt are server-controlled.
 */
public class CreateProjectRequestDTO {
    private String projectTitle;
    private String description;
    private String githubUrl;
    private Long ownerId;
    private List<String> techStack;

    public CreateProjectRequestDTO() {}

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
