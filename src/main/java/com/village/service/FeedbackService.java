package com.village.service;

import com.village.dto.FeedbackDto;
import com.village.dto.FeedbackRequest;
import com.village.entity.Complaint;
import com.village.entity.ComplaintStatus;
import com.village.entity.Feedback;
import com.village.entity.User;
import com.village.exception.BadRequestException;
import com.village.exception.ResourceNotFoundException;
import com.village.repository.ComplaintRepository;
import com.village.repository.FeedbackRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FeedbackService {

    private final FeedbackRepository feedbackRepository;
    private final ComplaintRepository complaintRepository;
    private final UserService userService;

    public FeedbackService(
            FeedbackRepository feedbackRepository,
            ComplaintRepository complaintRepository,
            UserService userService) {
        this.feedbackRepository = feedbackRepository;
        this.complaintRepository = complaintRepository;
        this.userService = userService;
    }

    @Transactional
    public FeedbackDto submitFeedback(String email, FeedbackRequest request) {
        User citizen = userService.getByEmail(email);
        Complaint complaint = complaintRepository.findById(request.complaintId())
                .orElseThrow(() -> new ResourceNotFoundException("Complaint not found: " + request.complaintId()));

        if (!complaint.getUser().getUserId().equals(citizen.getUserId())) {
            throw new AccessDeniedException("You can only submit feedback for your own complaints");
        }
        if (complaint.getStatus() != ComplaintStatus.RESOLVED) {
            throw new BadRequestException("Feedback can only be submitted after the complaint is resolved");
        }
        if (feedbackRepository.existsByComplaintComplaintId(complaint.getComplaintId())) {
            throw new BadRequestException("Feedback has already been submitted for this complaint");
        }

        Feedback feedback = new Feedback();
        feedback.setComplaint(complaint);
        feedback.setUser(citizen);
        feedback.setRating(request.rating());
        feedback.setComments(request.comments() != null ? request.comments().trim() : "");

        return FeedbackDto.from(feedbackRepository.save(feedback));
    }
}
