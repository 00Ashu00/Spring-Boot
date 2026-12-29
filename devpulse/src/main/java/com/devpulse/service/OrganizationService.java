package com.devpulse.service;

import com.devpulse.entity.Organization;
import com.devpulse.exception.ResourceNotFoundException;
import com.devpulse.repository.OrganizationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrganizationService {

    private final OrganizationRepository organizationRepository;

    @Transactional
    public Organization createOrganization(String name, String slug) {
        if (organizationRepository.existsBySlug(slug)) {
            throw new IllegalArgumentException("Organization slug already exists: " + slug);
        }
        Organization org = Organization.builder()
                .name(name)
                .slug(slug.toLowerCase().trim())
                .build();
        return organizationRepository.save(org);
    }

    @Transactional(readOnly = true)
    public List<Organization> getAllOrganizations() {
        return organizationRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Organization getById(Long id) {
        return organizationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Organization not found with id: " + id));
    }
}
