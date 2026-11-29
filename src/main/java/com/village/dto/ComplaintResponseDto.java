package com.village.dto;

import com.village.entity.Complaint;
import com.village.entity.ComplaintStatus;
import java.time.LocalDateTime;
import java.util.List;

public record ComplaintResponseDto(
        Long complaintId,
        Long userId,
        String citizenName,
        String citizenPhone,
        String title,
        String description,
        String category,
        String location,
        String imagePath,
        ComplaintStatus status,
        LocalDateTime createdAt,
        List<ComplaintUpdateDto> updates,
        FeedbackDto feedback
) {
    public static ComplaintResponseDto from(
            Complaint c,
            List<ComplaintUpdateDto> updates,
            FeedbackDto feedback) {
        return new ComplaintResponseDto(
                c.getComplaintId(),
                c.getUser().getUserId(),
                c.getUser().getName(),
                c.getUser().getPhone(),
                c.getTitle(),
                c.getDescription(),
                c.getCategory(),
                c.getLocation(),
                c.getImagePath(),
                c.getStatus(),
                c.getCreatedAt(),
                updates,
                feedback
        );
    }
}
