package com.devconnect.DevConnect.dto.project;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;

public class CreateProjectRequest {

    @NotBlank(message = "Project title is required")
    @Size(max = 255, message = "Project title must be at most 255 characters")
    private String projectTitle;

    @NotBlank(message = "Project description is required")
    @Size(max = 2000, message = "Project description must be at most 2000 characters")
    private String projectDescription;

    @NotNull(message = "Owner ID is required")
    private Long ownerId;

    @Size(max = 500, message = "GitHub URL must be at most 500 characters")
    @Pattern(
            regexp = "^$|^(https?://).*$",
            message = "GitHub URL must start with http:// or https://"
    )
    private String gitHubUrl;

    private List<String> skills;

    private List<Long> techStackSkillIds;

    private List<Long> memberIds;

    public CreateProjectRequest() {
    }

    public String getProjectTitle() {
        return projectTitle;
    }

    public void setProjectTitle(String projectTitle) {
        this.projectTitle = projectTitle;
    }

    public String getProjectDescription() {
        return projectDescription;
    }

    public void setProjectDescription(String projectDescription) {
        this.projectDescription = projectDescription;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }

    public String getGitHubUrl() {
        return gitHubUrl;
    }

    public void setGitHubUrl(String gitHubUrl) {
        this.gitHubUrl = gitHubUrl;
    }

    public List<String> getSkills() {
        return skills;
    }

    public void setSkills(List<String> skills) {
        this.skills = skills;
    }

    public List<Long> getTechStackSkillIds() {
        return techStackSkillIds;
    }

    public void setTechStackSkillIds(List<Long> techStackSkillIds) {
        this.techStackSkillIds = techStackSkillIds;
    }

    public List<Long> getMemberIds() {
        return memberIds;
    }

    public void setMemberIds(List<Long> memberIds) {
        this.memberIds = memberIds;
    }
}