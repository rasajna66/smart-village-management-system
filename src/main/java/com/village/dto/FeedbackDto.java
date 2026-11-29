package com.village.dto;

import com.village.entity.Feedback;
import java.time.LocalDateTime;

public record FeedbackDto(
        Long feedbackId,
        Long complaintId,
        Long userId,
        String userName,
        Integer rating,
        String comments,
        LocalDateTime createdAt
) {
    public static FeedbackDto from(Feedback f) {
        return new FeedbackDto(
                f.getFeedbackId(),
                f.getComplaint().getComplaintId(),
                f.getUser().getUserId(),
                f.getUser().getName(),
                f.getRating(),
                f.getComments(),
                f.getCreatedAt()
        );
    }
}
