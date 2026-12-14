package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.ProjectCreateRequest;
import com.devconnect.DevConnect.dto.ProjectPatchRequest;
import com.devconnect.DevConnect.dto.ProjectReplaceRequest;
import com.devconnect.DevConnect.dto.ProjectResponse;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.InvalidRequestException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.mapper.ProjectMapper;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.skills;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.repository.SkillsRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final SkillsRepository skillsRepository;
    private final ProjectMapper projectMapper;

    public ProjectServiceImpl(ProjectRepository projectRepository,
                              DeveloperRepository developerRepository,
                              SkillsRepository skillsRepository,
                              ProjectMapper projectMapper) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.skillsRepository = skillsRepository;
        this.projectMapper = projectMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getAllProjects() {
        return projectMapper.toResponseList(projectRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponse getProjectById(Long id) {
        if (id == null) {
            throw new InvalidRequestException("Project id must not be null");
        }
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + id));
        return projectMapper.toResponse(project);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getProjectsByTechStack(String tech) {
        if (isBlank(tech)) {
            return List.of();
        }
        return projectMapper.toResponseList(projectRepository.findBySkill(tech.trim()));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getProjectsByStatus(String status) {
        if (isBlank(status)) {
            return List.of();
        }
        return projectMapper.toResponseList(projectRepository.findByStatusIgnoreCase(status.trim()));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getProjectsByDeveloperId(Long developerId) {
        if (developerId == null) {
            throw new InvalidRequestException("Developer id must not be null");
        }
        if (!developerRepository.existsById(developerId)) {
            throw new ResourceNotFoundException("Developer not found with id: " + developerId);
        }
        return projectMapper.toResponseList(projectRepository.findProjectsByDeveloperId(developerId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> searchProjects(String tech, String status, Long ownerId, String name) {
        List<Project> candidates;
        if (!isBlank(tech)) {
            candidates = projectRepository.findBySkill(tech.trim());
        } else if (!isBlank(status)) {
            candidates = projectRepository.findByStatusIgnoreCase(status.trim());
        } else if (ownerId != null) {
            candidates = projectRepository.findByOwner_Id(ownerId);
        } else if (!isBlank(name)) {
            candidates = projectRepository.findByNameContainingIgnoreCase(name.trim());
        } else {
            candidates = projectRepository.findAll();
        }

        List<Project> filtered = candidates.stream()
                .filter(p -> isBlank(tech) || hasSkill(p, tech.trim()))
                .filter(p -> isBlank(status) || (p.getStatus() != null && p.getStatus().equalsIgnoreCase(status.trim())))
                .filter(p -> ownerId == null || Objects.equals(p.getOwnerId(), ownerId))
                .filter(p -> isBlank(name) || (p.getName() != null && p.getName().toLowerCase().contains(name.trim().toLowerCase())))
                .toList();

        return projectMapper.toResponseList(filtered);
    }

    @Override
    @Transactional
    public ProjectResponse createProject(ProjectCreateRequest request) {
        if (request == null || isBlank(request.getName())) {
            throw new InvalidRequestException("Project name is required");
        }

        String name = request.getName().trim();
        Developer owner = resolveOwner(request.getOwnerId());
        ensureUniqueProjectName(name, owner != null ? owner.getId() : null, null);

        List<skills> resolvedTechStack = resolveSkillNames(request.getTechStack());
        List<Developer> resolvedMembers = resolveMemberDevelopers(request.getMemberIds());

        Project project = projectMapper.toEntity(request, owner, resolvedTechStack);
        syncProjectMembers(project, resolvedMembers);

        Project saved = projectRepository.save(project);
        return projectMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public ProjectResponse replaceProject(Long id, ProjectReplaceRequest request) {
        if (id == null) {
            throw new InvalidRequestException("Project id must not be null");
        }
        Project existing = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + id));

        if (request == null || isBlank(request.getName())) {
            throw new InvalidRequestException("Project name is required");
        }

        String name = request.getName().trim();
        Developer owner = resolveOwner(request.getOwnerId());
        ensureUniqueProjectName(name, owner != null ? owner.getId() : null, id);

        List<skills> resolvedTechStack = resolveSkillNames(request.getTechStack());
        List<Developer> resolvedMembers = resolveMemberDevelopers(request.getMemberIds());

        projectMapper.applyReplace(existing, request, owner, resolvedTechStack);
        syncProjectMembers(existing, resolvedMembers);

        Project saved = projectRepository.save(existing);
        return projectMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public ProjectResponse updateProject(Long id, ProjectPatchRequest request) {
        if (id == null) {
            throw new InvalidRequestException("Project id must not be null");
        }
        Project existing = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + id));

        if (request == null || !request.hasUpdates()) {
            return projectMapper.toResponse(existing);
        }

        if (request.isProvided("name") && isBlank(request.getName())) {
            throw new InvalidRequestException("Project name cannot be null or blank");
        }
        if (request.isProvided("status") && isBlank(request.getStatus())) {
            throw new InvalidRequestException("Project status cannot be null or blank");
        }

        String targetName = request.isProvided("name") ? request.getName().trim() : existing.getName();
        Developer targetOwner = request.isProvided("ownerId")
                ? resolveOwner(request.getOwnerId())
                : existing.getOwner();
        Long targetOwnerId = targetOwner != null ? targetOwner.getId() : null;

        ensureUniqueProjectName(targetName, targetOwnerId, id);

        List<Developer> targetMembers = request.isProvided("memberIds")
                ? resolveMemberDevelopers(request.getMemberIds())
                : null;
        List<skills> targetTechStack = request.isProvided("techStack")
                ? resolveSkillNames(request.getTechStack())
                : null;

        if (request.isProvided("name")) {
            existing.setName(targetName);
        }
        if (request.isProvided("description")) {
            existing.setDescription(request.getDescription());
        }
        if (request.isProvided("status")) {
            existing.setStatus(request.getStatus().trim());
        }
        if (request.isProvided("repositoryUrl")) {
            existing.setRepositoryUrl(request.getRepositoryUrl());
        }
        if (request.isProvided("liveUrl")) {
            existing.setLiveUrl(request.getLiveUrl());
        }
        if (request.isProvided("ownerId")) {
            existing.setOwner(targetOwner);
        }
        if (targetTechStack != null) {
            existing.setTechStack(targetTechStack);
        }
        if (targetMembers != null) {
            syncProjectMembers(existing, targetMembers);
        }

        existing.setUpdatedAt(LocalDateTime.now());
        Project saved = projectRepository.save(existing);
        return projectMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public void deleteProject(Long id) {
        if (id == null) {
            throw new InvalidRequestException("Project id must not be null");
        }
        if (!projectRepository.existsById(id)) {
            throw new ResourceNotFoundException("Project not found with id: " + id);
        }
        projectRepository.deleteById(id);
    }

    private Developer resolveOwner(Long ownerId) {
        if (ownerId == null) {
            return null;
        }
        return developerRepository.findById(ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Owner developer not found with id: " + ownerId));
    }

    private List<Developer> resolveMemberDevelopers(List<Long> memberIds) {
        List<Developer> developers = new ArrayList<>();
        if (memberIds == null) {
            return developers;
        }
        Set<Long> uniqueIds = new LinkedHashSet<>();
        for (Long memberId : memberIds) {
            if (memberId == null) {
                throw new InvalidRequestException("Member developer ID must not be null");
            }
            if (uniqueIds.add(memberId)) {
                Developer dev = developerRepository.findById(memberId)
                        .orElseThrow(() -> new ResourceNotFoundException("Member developer not found with id: " + memberId));
                developers.add(dev);
            }
        }
        return developers;
    }

    private void syncProjectMembers(Project project, List<Developer> targetMembers) {
        Set<Long> targetIds = new LinkedHashSet<>();
        for (Developer dev : targetMembers) {
            targetIds.add(dev.getId());
        }

        project.getMembers().removeIf(existingMember ->
                existingMember.getDeveloper() == null || !targetIds.contains(existingMember.getDeveloper().getId()));

        Set<Long> currentIds = new LinkedHashSet<>();
        for (ProjectMember existingMember : project.getMembers()) {
            if (existingMember.getDeveloper() != null) {
                currentIds.add(existingMember.getDeveloper().getId());
            }
        }

        for (Developer dev : targetMembers) {
            if (!currentIds.contains(dev.getId())) {
                project.addMember(new ProjectMember(project, dev, "MEMBER"));
            }
        }
    }

    private List<skills> resolveSkillNames(List<String> skillNames) {
        List<skills> resolved = new ArrayList<>();
        if (skillNames == null) {
            return resolved;
        }
        for (String raw : skillNames) {
            if (!isBlank(raw)) {
                String trimmed = raw.trim();
                skills skill = skillsRepository.findByNameIgnoreCase(trimmed)
                        .orElseGet(() -> skillsRepository.save(new skills(trimmed)));
                if (!resolved.contains(skill)) {
                    resolved.add(skill);
                }
            }
        }
        return resolved;
    }

    private void ensureUniqueProjectName(String name, Long ownerId, Long excludeProjectId) {
        boolean duplicate;
        if (ownerId == null) {
            duplicate = excludeProjectId == null
                    ? projectRepository.existsByNameIgnoreCaseAndOwnerIsNull(name)
                    : projectRepository.existsByNameIgnoreCaseAndOwnerIsNullAndIdNot(name, excludeProjectId);
        } else {
            duplicate = excludeProjectId == null
                    ? projectRepository.existsByNameIgnoreCaseAndOwner_Id(name, ownerId)
                    : projectRepository.existsByNameIgnoreCaseAndOwner_IdAndIdNot(name, ownerId, excludeProjectId);
        }
        if (duplicate) {
            throw new DuplicateResourceException("Project with this name already exists for the specified owner");
        }
    }

    private boolean hasSkill(Project project, String tech) {
        if (project.getTechStack() == null) {
            return false;
        }
        return project.getTechStack().stream()
                .anyMatch(s -> s != null && s.getName() != null && s.getName().equalsIgnoreCase(tech));
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
