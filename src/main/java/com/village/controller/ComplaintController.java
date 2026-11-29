package com.village.controller;

import com.village.dto.ComplaintResponseDto;
import com.village.dto.ComplaintStatusUpdateRequest;
import com.village.entity.ComplaintStatus;
import com.village.service.ComplaintService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/complaints")
public class ComplaintController {

    private final ComplaintService complaintService;

    public ComplaintController(ComplaintService complaintService) {
        this.complaintService = complaintService;
    }

    public record ComplaintJsonRequest(
            @NotBlank String title,
            @NotBlank String description,
            @NotBlank String category,
            @NotBlank String location
    ) {}

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ComplaintResponseDto> submitMultipart(
            Authentication authentication,
            @RequestParam("title") String title,
            @RequestParam("description") String description,
            @RequestParam("category") String category,
            @RequestParam("location") String location,
            @RequestParam(value = "image", required = false) MultipartFile image) {
        ComplaintResponseDto created = complaintService.submitComplaint(
                authentication.getName(), title, description, category, location, image);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ComplaintResponseDto> submitJson(
            Authentication authentication,
            @Valid @RequestBody ComplaintJsonRequest request) {
        ComplaintResponseDto created = complaintService.submitComplaint(
                authentication.getName(),
                request.title(),
                request.description(),
                request.category(),
                request.location(),
                null);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/my")
    public ResponseEntity<List<ComplaintResponseDto>> getMyComplaints(Authentication authentication) {
        return ResponseEntity.ok(complaintService.getMyComplaints(authentication.getName()));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<ComplaintResponseDto>> getAllComplaints(
            @RequestParam(required = false) ComplaintStatus status,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String query) {
        return ResponseEntity.ok(complaintService.getAllComplaints(status, category, query));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ComplaintResponseDto> getComplaintById(
            @PathVariable Long id,
            Authentication authentication) {
        return ResponseEntity.ok(complaintService.getComplaintById(id, authentication.getName()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ComplaintResponseDto> updateOwnComplaint(
            @PathVariable Long id,
            Authentication authentication,
            @Valid @RequestBody ComplaintJsonRequest request) {
        return ResponseEntity.ok(complaintService.updateOwnComplaint(
                id,
                authentication.getName(),
                request.title(),
                request.description(),
                request.category(),
                request.location()
        ));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteComplaint(
            @PathVariable Long id,
            Authentication authentication) {
        complaintService.deleteOwnComplaint(id, authentication.getName());
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ComplaintResponseDto> updateComplaintStatus(
            @PathVariable Long id,
            Authentication authentication,
            @Valid @RequestBody ComplaintStatusUpdateRequest request) {
        return ResponseEntity.ok(complaintService.updateStatus(id, authentication.getName(), request));
    }
}
