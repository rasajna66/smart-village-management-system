package com.village.dto;

import java.util.List;

public record AdminDashboardDto(
        long totalCitizens,
        long totalComplaints,
        long pendingComplaints,
        long inProgressComplaints,
        long resolvedComplaints,
        long rejectedComplaints,
        long totalSchemes,
        long totalAnnouncements,
        List<CategoryCount> categoryStats
) {
    public record CategoryCount(String category, long count) {}
}
