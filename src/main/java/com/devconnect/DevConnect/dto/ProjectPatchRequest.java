package com.devconnect.DevConnect.dto;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Partial update DTO for Project.
 * Tracks which fields were explicitly included in the JSON payload so omitted fields stay unchanged,
 * while explicit null values can be handled explicitly.
 */
public class ProjectPatchRequest {
    private String name;
    private String description;
    private List<String> techStack;
    private String status;
    private String repositoryUrl;
    private String liveUrl;
    private Long ownerId;
    private List<Long> memberIds;

    private final Set<String> providedFields = new HashSet<>();

    public boolean isProvided(String fieldName) {
        return providedFields.contains(fieldName);
    }

    public boolean hasUpdates() {
        return !providedFields.isEmpty();
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
        this.providedFields.add("name");
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
        this.providedFields.add("description");
    }

    public List<String> getTechStack() {
        return techStack;
    }

    public void setTechStack(List<String> techStack) {
        this.techStack = techStack;
        this.providedFields.add("techStack");
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
        this.providedFields.add("status");
    }

    public String getRepositoryUrl() {
        return repositoryUrl;
    }

    public void setRepositoryUrl(String repositoryUrl) {
        this.repositoryUrl = repositoryUrl;
        this.providedFields.add("repositoryUrl");
    }

    public String getLiveUrl() {
        return liveUrl;
    }

    public void setLiveUrl(String liveUrl) {
        this.liveUrl = liveUrl;
        this.providedFields.add("liveUrl");
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
        this.providedFields.add("ownerId");
    }

    public List<Long> getMemberIds() {
        return memberIds;
    }

    public void setMemberIds(List<Long> memberIds) {
        this.memberIds = memberIds;
        this.providedFields.add("memberIds");
    }
}
