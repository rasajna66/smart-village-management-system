package com.village.service;

import com.village.dto.AdminDashboardDto;
import com.village.entity.ComplaintStatus;
import com.village.entity.Role;
import com.village.repository.AnnouncementRepository;
import com.village.repository.ComplaintRepository;
import com.village.repository.SchemeRepository;
import com.village.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AdminService {

    private final UserRepository userRepository;
    private final ComplaintRepository complaintRepository;
    private final SchemeRepository schemeRepository;
    private final AnnouncementRepository announcementRepository;

    public AdminService(
            UserRepository userRepository,
            ComplaintRepository complaintRepository,
            SchemeRepository schemeRepository,
            AnnouncementRepository announcementRepository) {
        this.userRepository = userRepository;
        this.complaintRepository = complaintRepository;
        this.schemeRepository = schemeRepository;
        this.announcementRepository = announcementRepository;
    }

    @Transactional(readOnly = true)
    public AdminDashboardDto getDashboardStats() {
        long totalCitizens = userRepository.countByRole(Role.CITIZEN);
        long totalComplaints = complaintRepository.count();
        long pending = complaintRepository.countByStatus(ComplaintStatus.PENDING);
        long inProgress = complaintRepository.countByStatus(ComplaintStatus.IN_PROGRESS);
        long resolved = complaintRepository.countByStatus(ComplaintStatus.RESOLVED);
        long rejected = complaintRepository.countByStatus(ComplaintStatus.REJECTED);
        long totalSchemes = schemeRepository.count();
        long totalAnnouncements = announcementRepository.count();

        List<AdminDashboardDto.CategoryCount> categoryStats = complaintRepository.countByCategory()
                .stream()
                .map(row -> new AdminDashboardDto.CategoryCount((String) row[0], ((Number) row[1]).longValue()))
                .toList();

        return new AdminDashboardDto(
                totalCitizens,
                totalComplaints,
                pending,
                inProgress,
                resolved,
                rejected,
                totalSchemes,
                totalAnnouncements,
                categoryStats
        );
    }
}
