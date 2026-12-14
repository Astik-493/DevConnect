package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.DeveloperCreateRequest;
import com.devconnect.DevConnect.dto.DeveloperPatchRequest;
import com.devconnect.DevConnect.dto.DeveloperReplaceRequest;
import com.devconnect.DevConnect.dto.DeveloperResponse;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.InvalidRequestException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.mapper.DeveloperMapper;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.skills;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillsRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillsRepository skillsRepository;
    private final DeveloperMapper developerMapper;

    public DeveloperServiceImpl(DeveloperRepository developerRepository,
                                SkillsRepository skillsRepository,
                                DeveloperMapper developerMapper) {
        this.developerRepository = developerRepository;
        this.skillsRepository = skillsRepository;
        this.developerMapper = developerMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponse> getAllDevelopers() {
        return developerMapper.toResponseList(developerRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public DeveloperResponse getDeveloperById(Long id) {
        if (id == null) {
            throw new InvalidRequestException("Developer id must not be null");
        }
        Developer developer = developerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Developer not found with id: " + id));
        return developerMapper.toResponse(developer);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponse> getDeveloperBySkill(String skill) {
        if (skill == null || skill.isBlank()) {
            return List.of();
        }
        return developerMapper.toResponseList(developerRepository.findBySkill(skill.trim()));
    }

    @Override
    @Transactional
    public DeveloperResponse createDeveloper(DeveloperCreateRequest request) {
        if (request == null
                || isBlank(request.getName())
                || isBlank(request.getEmail())
                || isBlank(request.getPhoneNumber())) {
            throw new InvalidRequestException("Name, email, and phoneNumber are required");
        }

        String email = request.getEmail().trim();
        String phone = request.getPhoneNumber().trim();

        if (developerRepository.existsByPhoneNumber(phone) || developerRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateResourceException("Developer with this email or phoneNumber already exists");
        }

        List<skills> resolvedSkills = resolveSkillNames(request.getSkills());
        Developer developer = developerMapper.toEntity(request, resolvedSkills);
        Developer saved = developerRepository.save(developer);
        return developerMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public DeveloperResponse replaceDeveloper(Long id, DeveloperReplaceRequest request) {
        if (id == null) {
            throw new InvalidRequestException("Developer id must not be null");
        }
        Developer existing = developerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Developer not found with id: " + id));

        if (request == null
                || isBlank(request.getName())
                || isBlank(request.getEmail())
                || isBlank(request.getPhoneNumber())) {
            throw new InvalidRequestException("Name, email, and phoneNumber are required");
        }

        String email = request.getEmail().trim();
        String phone = request.getPhoneNumber().trim();

        if (developerRepository.existsByPhoneNumberAndIdNot(phone, id)
                || developerRepository.existsByEmailIgnoreCaseAndIdNot(email, id)) {
            throw new DuplicateResourceException("Another developer with this email or phoneNumber already exists");
        }

        List<skills> resolvedSkills = resolveSkillNames(request.getSkills());
        developerMapper.applyReplace(existing, request, resolvedSkills);
        Developer saved = developerRepository.save(existing);
        return developerMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public DeveloperResponse updateDeveloper(Long id, DeveloperPatchRequest request) {
        if (id == null) {
            throw new InvalidRequestException("Developer id must not be null");
        }
        Developer existing = developerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Developer not found with id: " + id));

        if (request == null || !request.hasUpdates()) {
            return developerMapper.toResponse(existing);
        }

        if (request.isProvided("name") && isBlank(request.getName())) {
            throw new InvalidRequestException("Name cannot be null or blank");
        }
        if (request.isProvided("phoneNumber")) {
            if (isBlank(request.getPhoneNumber())) {
                throw new InvalidRequestException("Phone number cannot be null or blank");
            }
            if (developerRepository.existsByPhoneNumberAndIdNot(request.getPhoneNumber().trim(), id)) {
                throw new DuplicateResourceException("Another developer with this phoneNumber already exists");
            }
        }
        if (request.isProvided("email")) {
            if (isBlank(request.getEmail())) {
                throw new InvalidRequestException("Email cannot be null or blank");
            }
            if (developerRepository.existsByEmailIgnoreCaseAndIdNot(request.getEmail().trim(), id)) {
                throw new DuplicateResourceException("Another developer with this email already exists");
            }
        }

        if (request.isProvided("name")) {
            existing.setName(request.getName().trim());
        }
        if (request.isProvided("phoneNumber")) {
            existing.setPhoneNumber(request.getPhoneNumber().trim());
        }
        if (request.isProvided("email")) {
            existing.setEmail(request.getEmail().trim());
        }
        if (request.isProvided("bio")) {
            existing.setBio(request.getBio());
        }
        if (request.isProvided("city")) {
            existing.setCity(request.getCity());
        }
        if (request.isProvided("linkedInURL")) {
            existing.setLinkedInURL(request.getLinkedInURL());
        }
        if (request.isProvided("githubInURL")) {
            existing.setGithubInURL(request.getGithubInURL());
        }
        if (request.isProvided("yearsOfExperience")) {
            existing.setYearsOfExperience(request.getYearsOfExperience());
        }
        if (request.isProvided("skills")) {
            existing.setSkills(resolveSkillNames(request.getSkills()));
        }

        Developer saved = developerRepository.save(existing);
        return developerMapper.toResponse(saved);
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

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
