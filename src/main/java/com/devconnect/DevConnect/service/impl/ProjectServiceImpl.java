package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequest;
import com.devconnect.DevConnect.dto.project.ProjectResponse;
import com.devconnect.DevConnect.dto.project.ReplaceProjectRequest;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequest;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.ProjectMemberRole;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    public ProjectServiceImpl(ProjectRepository projectRepository,
                              DeveloperRepository developerRepository,
                              SkillRepository skillRepository) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getAllProjects() {
        return projectRepository.findAll()
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponse getProjectById(Long projectId) {
        return projectRepository.findById(projectId)
                .map(this::toResponse)
                .orElse(null);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getProjectBySkill(String skill) {
        if (skill == null || skill.isBlank()) {
            return List.of();
        }
        return projectRepository.findBySkill(skill.trim())
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getProjectByDeveloperId(Long developerId) {
        if (!developerRepository.existsById(developerId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Developer not found: " + developerId);
        }
        return projectRepository.findByDeveloperId(developerId)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public ProjectResponse createProject(CreateProjectRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Project request cannot be null");
        }
        if (request.getOwnerId() == null) {
            throw new IllegalArgumentException("Owner ID is required");
        }

        Developer owner = developerRepository.findById(request.getOwnerId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Owner not found with id: " + request.getOwnerId()));

        Project project = new Project();
        project.setProjectTitle(request.getProjectTitle());
        project.setProjectDescription(request.getProjectDescription());
        project.setGitHubUrl(request.getGitHubUrl());
        project.setProjectOwner(owner);
        project.setSkills(request.getSkills() != null ? new ArrayList<>(request.getSkills()) : new ArrayList<>());
        syncMembers(project, request.getMemberIds());
        project.setTechStack(resolveSkillsByIds(request.getTechStackSkillIds()));

        Project saved = projectRepository.save(project);
        return toResponse(saved);
    }

    @Override
    public ProjectResponse replaceProject(Long projectId, ReplaceProjectRequest request) {
        Project existing = projectRepository.findById(projectId).orElse(null);
        if (existing == null) {
            return null;
        }
        if (request == null) {
            throw new IllegalArgumentException("Project request cannot be null");
        }

        existing.setProjectTitle(request.getProjectTitle());
        existing.setProjectDescription(request.getProjectDescription());
        existing.setGitHubUrl(request.getGitHubUrl());
        existing.setSkills(request.getSkills() != null ? new ArrayList<>(request.getSkills()) : new ArrayList<>());
        syncMembers(existing, request.getMemberIds());
        existing.setTechStack(resolveSkillsByIds(request.getTechStackSkillIds()));

        Project saved = projectRepository.saveAndFlush(existing);
        return toResponse(saved);
    }

    @Override
    public ProjectResponse updateProject(Long projectId, UpdateProjectRequest request) {
        Project existing = projectRepository.findById(projectId).orElse(null);
        if (existing == null) {
            return null;
        }
        if (request == null) {
            return toResponse(existing);
        }

        if (request.getProjectTitle() != null) {
            existing.setProjectTitle(request.getProjectTitle());
        }
        if (request.getProjectDescription() != null) {
            existing.setProjectDescription(request.getProjectDescription());
        }
        if (request.getGitHubUrl() != null) {
            existing.setGitHubUrl(request.getGitHubUrl());
        }
        if (request.getSkills() != null) {
            existing.setSkills(new ArrayList<>(request.getSkills()));
        }
        if (request.getMemberIds() != null) {
            syncMembers(existing, request.getMemberIds());
        }
        if (request.getTechStackSkillIds() != null) {
            existing.setTechStack(resolveSkillsByIds(request.getTechStackSkillIds()));
        }

        Project saved = projectRepository.saveAndFlush(existing);
        return toResponse(saved);
    }

    // Adds and removes ProjectMember rows so they match the requested IDs.
    private void syncMembers(Project project, List<Long> ids) {
        Set<Long> wanted = ids == null ? new HashSet<>() : new HashSet<>(ids);
        project.getMembers().removeIf(m -> !wanted.contains(m.getDeveloper().getId()));
        project.getMembers().forEach(m -> wanted.remove(m.getDeveloper().getId()));

        for (Long id : wanted) {
            Developer developer = developerRepository.findById(id)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.BAD_REQUEST, "Developer not found: " + id));
            ProjectMember member = new ProjectMember();
            member.setProject(project);
            member.setDeveloper(developer);
            member.setRole(ProjectMemberRole.MEMBER);
            project.getMembers().add(member);
        }
    }

    private ProjectResponse toResponse(Project project) {
        ProjectResponse response = new ProjectResponse();
        response.setProjectId(project.getProjectId());
        response.setProjectTitle(project.getProjectTitle());
        response.setProjectDescription(project.getProjectDescription());
        response.setGitHubUrl(project.getGitHubUrl());
        response.setProjectCreatedAt(project.getProjectCreatedAt());
        response.setSkills(project.getSkills() != null ? new ArrayList<>(project.getSkills()) : new ArrayList<>());
        response.setMemberIds(project.getMembers()
                .stream()
                .map(m -> m.getDeveloper().getId())
                .collect(Collectors.toList()));

        if (project.getProjectOwner() != null) {
            response.setOwnerId(project.getProjectOwner().getId());
            response.setOwnerName(project.getProjectOwner().getName());
        }

        if (project.getTechStack() != null) {
            List<String> techNames = project.getTechStack()
                    .stream()
                    .map(Skill::getName)
                    .collect(Collectors.toList());
            response.setTechStack(techNames);
        } else {
            response.setTechStack(new ArrayList<>());
        }

        return response;
    }

    private List<Skill> resolveSkillsByIds(List<Long> skillIds) {
        if (skillIds == null || skillIds.isEmpty()) {
            return new ArrayList<>();
        }
        List<Skill> foundSkills = skillRepository.findAllById(skillIds);
        Set<Long> uniqueRequestedIds = new HashSet<>(skillIds);
        if (foundSkills.size() != uniqueRequestedIds.size()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "One or more skill IDs do not exist");
        }
        return new ArrayList<>(foundSkills);
    }
}