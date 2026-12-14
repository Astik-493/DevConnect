package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.*;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.skills;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Component
public class ProjectMapper {

    public Project toEntity(ProjectCreateRequest request, Developer owner, List<skills> resolvedTechStack) {
        Project project = new Project();
        project.setName(request.getName().trim());
        project.setDescription(request.getDescription());
        project.setStatus(hasText(request.getStatus()) ? request.getStatus().trim() : "OPEN");
        project.setRepositoryUrl(request.getRepositoryUrl());
        project.setLiveUrl(request.getLiveUrl());
        project.setOwner(owner);
        project.setTechStack(resolvedTechStack != null ? resolvedTechStack : new ArrayList<>());
        return project;
    }

    public void applyReplace(Project existing, ProjectReplaceRequest request, Developer owner, List<skills> resolvedTechStack) {
        existing.setName(request.getName().trim());
        existing.setDescription(request.getDescription());
        existing.setStatus(hasText(request.getStatus()) ? request.getStatus().trim() : "OPEN");
        existing.setRepositoryUrl(request.getRepositoryUrl());
        existing.setLiveUrl(request.getLiveUrl());
        existing.setOwner(owner);
        existing.setTechStack(resolvedTechStack != null ? resolvedTechStack : new ArrayList<>());
        existing.setUpdatedAt(LocalDateTime.now());
    }

    public ProjectResponse toResponse(Project project) {
        if (project == null) {
            return null;
        }
        ProjectResponse response = new ProjectResponse();
        response.setId(project.getId());
        response.setName(project.getName());
        response.setDescription(project.getDescription());
        response.setStatus(project.getStatus());
        response.setRepositoryUrl(project.getRepositoryUrl());
        response.setLiveUrl(project.getLiveUrl());
        response.setCreatedAt(project.getCreatedAt());
        response.setUpdatedAt(project.getUpdatedAt());

        List<String> techNames = new ArrayList<>();
        if (project.getTechStack() != null) {
            for (skills skill : project.getTechStack()) {
                if (skill != null && skill.getName() != null) {
                    techNames.add(skill.getName());
                }
            }
        }
        response.setTechStack(techNames);

        Developer owner = project.getOwner();
        if (owner != null) {
            response.setOwnerId(owner.getId());
            response.setOwner(new DeveloperSummaryDTO(owner.getId(), owner.getName(), owner.getEmail()));
        }

        List<Long> memberIds = new ArrayList<>();
        List<ProjectMemberSummaryDTO> memberSummaries = new ArrayList<>();
        if (project.getMembers() != null) {
            for (ProjectMember member : project.getMembers()) {
                if (member != null && member.getDeveloper() != null) {
                    Developer dev = member.getDeveloper();
                    memberIds.add(dev.getId());
                    memberSummaries.add(new ProjectMemberSummaryDTO(dev.getId(), dev.getName(), member.getRole()));
                }
            }
        }
        response.setMemberIds(memberIds);
        response.setMembers(memberSummaries);

        return response;
    }

    public List<ProjectResponse> toResponseList(List<Project> projects) {
        List<ProjectResponse> responses = new ArrayList<>();
        if (projects != null) {
            for (Project project : projects) {
                responses.add(toResponse(project));
            }
        }
        return responses;
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
