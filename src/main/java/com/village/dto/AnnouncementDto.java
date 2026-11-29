package com.village.dto;

import com.village.entity.Announcement;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record AnnouncementDto(
        Long announcementId,
        String title,
        String description,
        LocalDate announcementDate,
        String createdByName,
        LocalDateTime createdAt
) {
    public static AnnouncementDto from(Announcement a) {
        return new AnnouncementDto(
                a.getAnnouncementId(),
                a.getTitle(),
                a.getDescription(),
                a.getAnnouncementDate(),
                a.getCreatedBy() != null ? a.getCreatedBy().getName() : "Gram Panchayat Admin",
                a.getCreatedAt()
        );
    }
}
