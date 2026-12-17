package com.devconnect.DevConnect.dto.project;

/**
 * Small, bounded view of a developer used inside project responses
 * (instead of nesting the whole Developer entity).
 */
public class DeveloperSummaryDTO {
    private Long id;
    private String name;

    public DeveloperSummaryDTO() {}

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
