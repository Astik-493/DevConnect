package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.DeveloperCreateRequest;
import com.devconnect.DevConnect.dto.DeveloperReplaceRequest;
import com.devconnect.DevConnect.dto.DeveloperResponse;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.skills;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class DeveloperMapper {

    public Developer toEntity(DeveloperCreateRequest request, List<skills> resolvedSkills) {
        Developer developer = new Developer();
        developer.setName(request.getName().trim());
        developer.setPhoneNumber(request.getPhoneNumber().trim());
        developer.setEmail(request.getEmail().trim());
        developer.setBio(request.getBio());
        developer.setCity(request.getCity());
        developer.setLinkedInURL(request.getLinkedInURL());
        developer.setGithubInURL(request.getGithubInURL());
        developer.setYearsOfExperience(request.getYearsOfExperience());
        developer.setSkills(resolvedSkills != null ? resolvedSkills : new ArrayList<>());
        return developer;
    }

    public void applyReplace(Developer existing, DeveloperReplaceRequest request, List<skills> resolvedSkills) {
        existing.setName(request.getName().trim());
        existing.setPhoneNumber(request.getPhoneNumber().trim());
        existing.setEmail(request.getEmail().trim());
        existing.setBio(request.getBio());
        existing.setCity(request.getCity());
        existing.setLinkedInURL(request.getLinkedInURL());
        existing.setGithubInURL(request.getGithubInURL());
        existing.setYearsOfExperience(request.getYearsOfExperience());
        existing.setSkills(resolvedSkills != null ? resolvedSkills : new ArrayList<>());
    }

    public DeveloperResponse toResponse(Developer developer) {
        if (developer == null) {
            return null;
        }
        DeveloperResponse response = new DeveloperResponse();
        response.setId(developer.getId());
        response.setName(developer.getName());
        response.setPhoneNumber(developer.getPhoneNumber());
        response.setEmail(developer.getEmail());
        response.setBio(developer.getBio());
        response.setCity(developer.getCity());
        response.setLinkedInURL(developer.getLinkedInURL());
        response.setGithubInURL(developer.getGithubInURL());
        response.setYearsOfExperience(developer.getYearsOfExperience());
        response.setCreatedAt(developer.getCreatedAt());

        List<String> skillNames = new ArrayList<>();
        if (developer.getSkills() != null) {
            for (skills skill : developer.getSkills()) {
                if (skill != null && skill.getName() != null) {
                    skillNames.add(skill.getName());
                }
            }
        }
        response.setSkills(skillNames);
        return response;
    }

    public List<DeveloperResponse> toResponseList(List<Developer> developers) {
        List<DeveloperResponse> responses = new ArrayList<>();
        if (developers != null) {
            for (Developer developer : developers) {
                responses.add(toResponse(developer));
            }
        }
        return responses;
    }
}
