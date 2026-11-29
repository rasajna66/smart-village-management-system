package com.village.service;

import com.village.dto.SchemeRequest;
import com.village.entity.Scheme;
import com.village.exception.ResourceNotFoundException;
import com.village.repository.SchemeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SchemeService {

    private final SchemeRepository schemeRepository;

    public SchemeService(SchemeRepository schemeRepository) {
        this.schemeRepository = schemeRepository;
    }

    public List<Scheme> getAllSchemes() {
        return schemeRepository.findAllByOrderByCreatedAtDesc();
    }

    public Scheme getSchemeById(Long id) {
        return schemeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Scheme not found: " + id));
    }

    @Transactional
    public Scheme createScheme(SchemeRequest request) {
        Scheme scheme = new Scheme();
        apply(scheme, request);
        return schemeRepository.save(scheme);
    }

    @Transactional
    public Scheme updateScheme(Long id, SchemeRequest request) {
        Scheme scheme = getSchemeById(id);
        apply(scheme, request);
        return schemeRepository.save(scheme);
    }

    @Transactional
    public void deleteScheme(Long id) {
        if (!schemeRepository.existsById(id)) {
            throw new ResourceNotFoundException("Scheme not found: " + id);
        }
        schemeRepository.deleteById(id);
    }

    private void apply(Scheme scheme, SchemeRequest request) {
        scheme.setSchemeName(request.schemeName().trim());
        scheme.setDescription(request.description().trim());
        scheme.setEligibility(request.eligibility().trim());
        scheme.setRequiredDocuments(request.requiredDocuments().trim());
        scheme.setApplicationLink(request.applicationLink() != null ? request.applicationLink().trim() : null);
    }
}
