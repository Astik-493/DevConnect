package com.devconnect.DevConnect.dto;

public class ProjectMemberSummaryDTO {
    private Long developerId;
    private String developerName;
    private String role;

    public ProjectMemberSummaryDTO() {
    }

    public ProjectMemberSummaryDTO(Long developerId, String developerName, String role) {
        this.developerId = developerId;
        this.developerName = developerName;
        this.role = role;
    }

    public Long getDeveloperId() {
        return developerId;
    }

    public void setDeveloperId(Long developerId) {
        this.developerId = developerId;
    }

    public String getDeveloperName() {
        return developerName;
    }

    public void setDeveloperName(String developerName) {
        this.developerName = developerName;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}
