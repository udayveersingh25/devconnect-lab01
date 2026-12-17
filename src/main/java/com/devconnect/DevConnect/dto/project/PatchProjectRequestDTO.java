package com.devconnect.DevConnect.dto.project;

import java.util.List;

/**
 * Request body for PATCH /api/v1/projects/{id} (partial update).
 * Every field is optional. A field that is omitted OR sent as null is left unchanged.
 * If techStack is sent, it replaces the whole tech stack.
 * If ownerId is sent, it must be an existing developer.
 */
public class PatchProjectRequestDTO {
    private String projectTitle;
    private String description;
    private String githubUrl;
    private Long ownerId;
    private List<String> techStack;

    public PatchProjectRequestDTO() {}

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
