package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.DeveloperCreateRequest;
import com.devconnect.DevConnect.dto.DeveloperPatchRequest;
import com.devconnect.DevConnect.dto.DeveloperReplaceRequest;
import com.devconnect.DevConnect.dto.DeveloperResponse;

import java.util.List;

public interface DeveloperService {

    List<DeveloperResponse> getAllDevelopers();

    DeveloperResponse getDeveloperById(Long id);

    List<DeveloperResponse> getDeveloperBySkill(String skill);

    DeveloperResponse createDeveloper(DeveloperCreateRequest request);

    DeveloperResponse replaceDeveloper(Long id, DeveloperReplaceRequest request);

    DeveloperResponse updateDeveloper(Long id, DeveloperPatchRequest request);
}
