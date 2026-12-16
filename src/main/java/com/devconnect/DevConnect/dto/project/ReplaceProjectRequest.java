package com.devconnect.DevConnect.dto.project;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;

public class ReplaceProjectRequest {

    @NotBlank(message = "Project title is required")
    @Size(max = 255, message = "Project title must be at most 255 characters")
    private String projectTitle;

    @NotBlank(message = "Project description is required")
    @Size(max = 2000, message = "Project description must be at most 2000 characters")
    private String projectDescription;

    @Size(max = 500, message = "GitHub URL must be at most 500 characters")
    @Pattern(
            regexp = "^$|^(https?://).*$",
            message = "GitHub URL must start with http:// or https://"
    )
    private String gitHubUrl;

    private List<String> skills;

    private List<Long> techStackSkillIds;

    private List<Long> memberIds;

    public ReplaceProjectRequest() {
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