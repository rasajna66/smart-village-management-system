package com.village.dto;

import com.village.entity.ComplaintStatus;
import com.village.entity.ComplaintUpdate;
import java.time.LocalDateTime;

public record ComplaintUpdateDto(
        Long updateId,
        ComplaintStatus oldStatus,
        ComplaintStatus newStatus,
        String remarks,
        String updatedByName,
        LocalDateTime updatedAt
) {
    public static ComplaintUpdateDto from(ComplaintUpdate u) {
        return new ComplaintUpdateDto(
                u.getUpdateId(),
                u.getOldStatus(),
                u.getNewStatus(),
                u.getRemarks(),
                u.getUpdatedBy() != null ? u.getUpdatedBy().getName() : "System",
                u.getUpdatedAt()
        );
    }
}
