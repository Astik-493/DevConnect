package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.ProjectCreateRequest;
import com.devconnect.DevConnect.dto.ProjectPatchRequest;
import com.devconnect.DevConnect.dto.ProjectReplaceRequest;
import com.devconnect.DevConnect.dto.ProjectResponse;

import java.util.List;

public interface ProjectService {

    List<ProjectResponse> getAllProjects();

    ProjectResponse getProjectById(Long id);

    List<ProjectResponse> getProjectsByTechStack(String tech);

    List<ProjectResponse> getProjectsByStatus(String status);

    List<ProjectResponse> getProjectsByDeveloperId(Long developerId);

    List<ProjectResponse> searchProjects(String tech, String status, Long ownerId, String name);

    ProjectResponse createProject(ProjectCreateRequest request);

    ProjectResponse replaceProject(Long id, ProjectReplaceRequest request);

    ProjectResponse updateProject(Long id, ProjectPatchRequest request);

    void deleteProject(Long id);
}
