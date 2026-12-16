package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.dto.developer.ReplaceDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequest;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    public DeveloperServiceImpl(DeveloperRepository developerRepository,
                                SkillRepository skillRepository) {
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponse> getAllDevelopers() {
        return developerRepository.findAll()
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<DeveloperResponse> getDeveloperById(Long id) {
        return developerRepository.findById(id).map(this::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponse> getDeveloperBySkill(String skill) {
        return developerRepository.getDeveloperBySkill(skill)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public DeveloperResponse createDeveloper(CreateDeveloperRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Developer request cannot be null");
        }
        checkDuplicates(request.getEmail(), request.getPhoneNumber(), null);

        Developer developer = new Developer();
        developer.setName(request.getName());
        developer.setEmail(request.getEmail());
        developer.setPhoneNumber(request.getPhoneNumber());
        developer.setBio(request.getBio());
        developer.setCity(request.getCity());
        developer.setLinkedInURL(request.getLinkedInUrl());
        developer.setGithubInURL(request.getGithubUrl());
        developer.setYearsOfExperience(request.getYearsOfExperience());
        developer.setSkills(resolveSkillsByIds(request.getSkillIds()));

        Developer saved = developerRepository.save(developer);
        return toResponse(saved);
    }

    @Override
    public DeveloperResponse replaceDeveloper(Long id, ReplaceDeveloperRequest request) {
        Developer existing = developerRepository.findById(id).orElse(null);
        if (existing == null) {
            return null;
        }
        if (request == null) {
            throw new IllegalArgumentException("Developer request cannot be null");
        }

        checkDuplicates(request.getEmail(), request.getPhoneNumber(), id);

        existing.setName(request.getName());
        existing.setEmail(request.getEmail());
        existing.setPhoneNumber(request.getPhoneNumber());
        existing.setBio(request.getBio());
        existing.setCity(request.getCity());
        existing.setLinkedInURL(request.getLinkedInUrl());
        existing.setGithubInURL(request.getGithubUrl());
        existing.setYearsOfExperience(request.getYearsOfExperience());
        existing.setSkills(resolveSkillsByIds(request.getSkillIds()));

        Developer saved = developerRepository.saveAndFlush(existing);
        return toResponse(saved);
    }

    @Override
    public DeveloperResponse updateDeveloper(Long id, UpdateDeveloperRequest request) {
        Developer existing = developerRepository.findById(id).orElse(null);
        if (existing == null) {
            return null;
        }
        if (request == null) {
            return toResponse(existing);
        }

        checkDuplicates(request.getEmail(), request.getPhoneNumber(), id);

        if (request.getName() != null) {
            existing.setName(request.getName());
        }
        if (request.getPhoneNumber() != null) {
            existing.setPhoneNumber(request.getPhoneNumber());
        }
        if (request.getEmail() != null) {
            existing.setEmail(request.getEmail());
        }
        if (request.getBio() != null) {
            existing.setBio(request.getBio());
        }
        if (request.getCity() != null) {
            existing.setCity(request.getCity());
        }
        if (request.getLinkedInUrl() != null) {
            existing.setLinkedInURL(request.getLinkedInUrl());
        }
        if (request.getGithubUrl() != null) {
            existing.setGithubInURL(request.getGithubUrl());
        }
        if (request.getYearsOfExperience() != null) {
            existing.setYearsOfExperience(request.getYearsOfExperience());
        }
        if (request.getSkillIds() != null) {
            existing.setSkills(resolveSkillsByIds(request.getSkillIds()));
        }

        Developer saved = developerRepository.saveAndFlush(existing);
        return toResponse(saved);
    }

    // currentId is null on create; on update, the developer's own values are allowed.
    private void checkDuplicates(String email, String phoneNumber, Long currentId) {
        if (email != null && developerRepository.findByEmail(email)
                .filter(d -> !d.getId().equals(currentId)).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already exists");
        }
        if (phoneNumber != null && developerRepository.findByPhoneNumber(phoneNumber)
                .filter(d -> !d.getId().equals(currentId)).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Phone number already exists");
        }
    }

    private DeveloperResponse toResponse(Developer developer) {
        DeveloperResponse response = new DeveloperResponse();
        response.setId(developer.getId());
        response.setName(developer.getName());
        response.setPhoneNumber(developer.getPhoneNumber());
        response.setEmail(developer.getEmail());
        response.setBio(developer.getBio());
        response.setCity(developer.getCity());
        response.setLinkedInUrl(developer.getLinkedInURL());
        response.setGithubUrl(developer.getGithubInURL());
        response.setYearsOfExperience(developer.getYearsOfExperience());
        response.setCreatedAt(developer.getCreatedAt());
        response.setUpdatedAt(developer.getUpdatedAt());

        if (developer.getSkills() != null) {
            List<String> skillNames = developer.getSkills()
                    .stream()
                    .map(Skill::getName)
                    .collect(Collectors.toList());
            response.setSkills(skillNames);
        } else {
            response.setSkills(new ArrayList<>());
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