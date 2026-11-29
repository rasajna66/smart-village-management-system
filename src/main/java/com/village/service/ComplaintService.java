package com.village.service;

import com.village.dto.ComplaintResponseDto;
import com.village.dto.ComplaintStatusUpdateRequest;
import com.village.dto.ComplaintUpdateDto;
import com.village.dto.FeedbackDto;
import com.village.entity.Complaint;
import com.village.entity.ComplaintStatus;
import com.village.entity.ComplaintUpdate;
import com.village.entity.Role;
import com.village.entity.User;
import com.village.exception.BadRequestException;
import com.village.exception.ResourceNotFoundException;
import com.village.repository.ComplaintRepository;
import com.village.repository.ComplaintUpdateRepository;
import com.village.repository.FeedbackRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
public class ComplaintService {

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("jpg", "jpeg", "png", "webp", "gif");

    private final ComplaintRepository complaintRepository;
    private final ComplaintUpdateRepository complaintUpdateRepository;
    private final FeedbackRepository feedbackRepository;
    private final UserService userService;
    private final Path uploadRoot;

    public ComplaintService(
            ComplaintRepository complaintRepository,
            ComplaintUpdateRepository complaintUpdateRepository,
            FeedbackRepository feedbackRepository,
            UserService userService,
            @Value("${app.upload.dir:uploads}") String uploadDir) {
        this.complaintRepository = complaintRepository;
        this.complaintUpdateRepository = complaintUpdateRepository;
        this.feedbackRepository = feedbackRepository;
        this.userService = userService;
        this.uploadRoot = Paths.get(uploadDir).toAbsolutePath().normalize();
    }

    @Transactional
    public ComplaintResponseDto submitComplaint(
            String email,
            String title,
            String description,
            String category,
            String location,
            MultipartFile image) {

        if (title == null || title.isBlank()) throw new BadRequestException("Title is required");
        if (description == null || description.isBlank()) throw new BadRequestException("Description is required");
        if (category == null || category.isBlank()) throw new BadRequestException("Category is required");
        if (location == null || location.isBlank()) throw new BadRequestException("Location is required");

        User citizen = userService.getByEmail(email);

        Complaint complaint = new Complaint();
        complaint.setUser(citizen);
        complaint.setTitle(title.trim());
        complaint.setDescription(description.trim());
        complaint.setCategory(category.trim());
        complaint.setLocation(location.trim());
        complaint.setStatus(ComplaintStatus.PENDING);

        if (image != null && !image.isEmpty()) {
            complaint.setImagePath(saveImage(image));
        }

        Complaint saved = complaintRepository.save(complaint);

        ComplaintUpdate initialUpdate = new ComplaintUpdate();
        initialUpdate.setComplaint(saved);
        initialUpdate.setUpdatedBy(citizen);
        initialUpdate.setOldStatus(null);
        initialUpdate.setNewStatus(ComplaintStatus.PENDING);
        initialUpdate.setRemarks("Complaint registered by citizen.");
        complaintUpdateRepository.save(initialUpdate);

        return toDto(saved);
    }

    @Transactional(readOnly = true)
    public List<ComplaintResponseDto> getMyComplaints(String email) {
        User citizen = userService.getByEmail(email);
        return complaintRepository.findByUserUserIdOrderByCreatedAtDesc(citizen.getUserId())
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ComplaintResponseDto> getAllComplaints(ComplaintStatus status, String category, String query) {
        String normalizedCategory = (category != null && !category.isBlank()) ? category.trim() : null;
        String normalizedQuery = (query != null && !query.isBlank()) ? query.trim() : null;

        List<Complaint> complaints = (status == null && normalizedCategory == null && normalizedQuery == null)
                ? complaintRepository.findAllByOrderByCreatedAtDesc()
                : complaintRepository.searchComplaints(status, normalizedCategory, normalizedQuery);

        return complaints.stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public ComplaintResponseDto getComplaintById(Long id, String requesterEmail) {
        Complaint complaint = complaintRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint not found: " + id));

        User requester = userService.getByEmail(requesterEmail);
        boolean isAdmin = requester.getRole() == Role.ADMIN;
        boolean isOwner = complaint.getUser().getUserId().equals(requester.getUserId());
        if (!isAdmin && !isOwner) {
            throw new AccessDeniedException("You are not authorized to view this complaint");
        }
        return toDto(complaint);
    }

    @Transactional
    public ComplaintResponseDto updateStatus(Long id, String adminEmail, ComplaintStatusUpdateRequest request) {
        Complaint complaint = complaintRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint not found: " + id));
        User admin = userService.getByEmail(adminEmail);

        ComplaintStatus oldStatus = complaint.getStatus();
        complaint.setStatus(request.status());
        Complaint saved = complaintRepository.save(complaint);

        ComplaintUpdate update = new ComplaintUpdate();
        update.setComplaint(saved);
        update.setUpdatedBy(admin);
        update.setOldStatus(oldStatus);
        update.setNewStatus(request.status());
        update.setRemarks(
                request.remarks() != null && !request.remarks().isBlank()
                        ? request.remarks().trim()
                        : "Status updated to " + request.status().name()
        );
        complaintUpdateRepository.save(update);

        return toDto(saved);
    }

    @Transactional
    public ComplaintResponseDto updateOwnComplaint(
            Long id,
            String citizenEmail,
            String title,
            String description,
            String category,
            String location) {
        Complaint complaint = complaintRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint not found: " + id));
        User requester = userService.getByEmail(citizenEmail);

        if (!complaint.getUser().getUserId().equals(requester.getUserId())) {
            throw new AccessDeniedException("You can only modify your own complaints");
        }
        if (complaint.getStatus() != ComplaintStatus.PENDING) {
            throw new BadRequestException("Only PENDING complaints can be edited");
        }

        if (title != null && !title.isBlank()) complaint.setTitle(title.trim());
        if (description != null && !description.isBlank()) complaint.setDescription(description.trim());
        if (category != null && !category.isBlank()) complaint.setCategory(category.trim());
        if (location != null && !location.isBlank()) complaint.setLocation(location.trim());

        return toDto(complaintRepository.save(complaint));
    }

    @Transactional
    public void deleteOwnComplaint(Long id, String requesterEmail) {
        Complaint complaint = complaintRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint not found: " + id));
        User requester = userService.getByEmail(requesterEmail);
        boolean isAdmin = requester.getRole() == Role.ADMIN;
        boolean isOwner = complaint.getUser().getUserId().equals(requester.getUserId());

        if (!isAdmin && !isOwner) {
            throw new AccessDeniedException("You are not authorized to delete this complaint");
        }
        if (!isAdmin && complaint.getStatus() != ComplaintStatus.PENDING) {
            throw new BadRequestException("Only PENDING complaints can be withdrawn");
        }
        complaintRepository.delete(complaint);
    }

    private ComplaintResponseDto toDto(Complaint complaint) {
        List<ComplaintUpdateDto> updates = complaintUpdateRepository
                .findByComplaintComplaintIdOrderByUpdatedAtAsc(complaint.getComplaintId())
                .stream()
                .map(ComplaintUpdateDto::from)
                .toList();

        FeedbackDto feedback = feedbackRepository
                .findByComplaintComplaintId(complaint.getComplaintId())
                .map(FeedbackDto::from)
                .orElse(null);

        return ComplaintResponseDto.from(complaint, updates, feedback);
    }

    private String saveImage(MultipartFile file) {
        String original = file.getOriginalFilename();
        String ext = "jpg";
        if (original != null && original.contains(".")) {
            ext = original.substring(original.lastIndexOf('.') + 1).toLowerCase();
        }
        if (!ALLOWED_EXTENSIONS.contains(ext)) {
            throw new BadRequestException("Unsupported image format. Allowed: jpg, jpeg, png, webp, gif");
        }

        try {
            Files.createDirectories(uploadRoot);
            String filename = "complaint-" + UUID.randomUUID() + "." + ext;
            Path target = uploadRoot.resolve(filename).normalize();
            if (!target.startsWith(uploadRoot)) {
                throw new BadRequestException("Invalid upload path");
            }
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
            return "/uploads/" + filename;
        } catch (IOException e) {
            throw new RuntimeException("Failed to store uploaded image", e);
        }
    }
}
