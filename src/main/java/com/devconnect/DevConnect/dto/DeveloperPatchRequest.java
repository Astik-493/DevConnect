package com.devconnect.DevConnect.dto;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Partial update DTO for Developer.
 * Tracks which fields were explicitly included in the JSON payload so omitted fields stay unchanged,
 * while explicit null values can be handled explicitly.
 */
public class DeveloperPatchRequest {
    private String name;
    private String phoneNumber;
    private String email;
    private String bio;
    private String city;
    private List<String> skills;
    private String linkedInURL;
    private String githubInURL;
    private Double yearsOfExperience;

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

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
        this.providedFields.add("phoneNumber");
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
        this.providedFields.add("email");
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
        this.providedFields.add("bio");
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
        this.providedFields.add("city");
    }

    public List<String> getSkills() {
        return skills;
    }

    public void setSkills(List<String> skills) {
        this.skills = skills;
        this.providedFields.add("skills");
    }

    public String getLinkedInURL() {
        return linkedInURL;
    }

    public void setLinkedInURL(String linkedInURL) {
        this.linkedInURL = linkedInURL;
        this.providedFields.add("linkedInURL");
    }

    public String getGithubInURL() {
        return githubInURL;
    }

    public void setGithubInURL(String githubInURL) {
        this.githubInURL = githubInURL;
        this.providedFields.add("githubInURL");
    }

    public Double getYearsOfExperience() {
        return yearsOfExperience;
    }

    public void setYearsOfExperience(Double yearsOfExperience) {
        this.yearsOfExperience = yearsOfExperience;
        this.providedFields.add("yearsOfExperience");
    }
}
