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

    @GetMapping("/api/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of(
                "status", "UP",
                "service", "Smart Village Management System"
        ));
    }
}
