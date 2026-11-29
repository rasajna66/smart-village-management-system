package com.village.controller;

import com.village.dto.VillageInfoRequest;
import com.village.entity.VillageInformation;
import com.village.service.VillageService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
public class VillageController {

    private final VillageService villageService;

    public VillageController(VillageService villageService) {
        this.villageService = villageService;
    }

    @GetMapping("/api/village")
    public ResponseEntity<VillageInformation> getVillageInfo() {
        return ResponseEntity.ok(villageService.getVillageInformation());
    }

    @PutMapping("/api/village")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<VillageInformation> updateVillageInfo(@Valid @RequestBody VillageInfoRequest request) {
        return ResponseEntity.ok(villageService.updateVillageInformation(request));
    }

    @GetMapping("/api")
    public ResponseEntity<Map<String, Object>> apiOverview() {
        return ResponseEntity.ok(Map.of(
                "application", "Smart Village Management System (SVMS)",
                "status", "UP",
                "endpoints", java.util.List.of(
                        "POST /api/auth/register",
                        "POST /api/auth/login",
                        "GET /api/users/me",
                        "PUT /api/users/me",
                        "GET /api/complaints/my",
                        "POST /api/complaints",
                        "PUT /api/complaints/{id}",
                        "DELETE /api/complaints/{id}",
                        "GET /api/complaints (ADMIN)",
                        "PUT /api/complaints/{id}/status (ADMIN)",
                        "GET /api/schemes",
                        "POST /api/schemes (ADMIN)",
                        "GET /api/announcements",
                        "POST /api/announcements (ADMIN)",
                        "GET /api/village",
                        "PUT /api/village (ADMIN)",
                        "POST /api/feedback",
                        "GET /api/admin/dashboard (ADMIN)",
                        "GET /api/admin/users (ADMIN)"
                )
        ));
    }

    @GetMapping("/api/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of(
                "status", "UP",
                "service", "Smart Village Management System"
        ));
    }
}
