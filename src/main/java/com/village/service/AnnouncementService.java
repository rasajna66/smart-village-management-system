package com.village.service;

import com.village.dto.AnnouncementDto;
import com.village.dto.AnnouncementRequest;
import com.village.entity.Announcement;
import com.village.entity.User;
import com.village.exception.ResourceNotFoundException;
import com.village.repository.AnnouncementRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AnnouncementService {

    private final AnnouncementRepository announcementRepository;
    private final UserService userService;

    public AnnouncementService(AnnouncementRepository announcementRepository, UserService userService) {
        this.announcementRepository = announcementRepository;
        this.userService = userService;
    }

    @Transactional(readOnly = true)
    public List<AnnouncementDto> getAllAnnouncements() {
        return announcementRepository.findAllByOrderByAnnouncementDateDescCreatedAtDesc()
                .stream()
                .map(AnnouncementDto::from)
                .toList();
    }

    @Transactional
    public AnnouncementDto createAnnouncement(String adminEmail, AnnouncementRequest request) {
        User admin = userService.getByEmail(adminEmail);
        Announcement announcement = new Announcement();
        announcement.setTitle(request.title().trim());
        announcement.setDescription(request.description().trim());
        announcement.setAnnouncementDate(request.announcementDate());
        announcement.setCreatedBy(admin);
        return AnnouncementDto.from(announcementRepository.save(announcement));
    }

    @Transactional
    public AnnouncementDto updateAnnouncement(Long id, AnnouncementRequest request) {
        Announcement announcement = announcementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Announcement not found: " + id));
        announcement.setTitle(request.title().trim());
        announcement.setDescription(request.description().trim());
        announcement.setAnnouncementDate(request.announcementDate());
        return AnnouncementDto.from(announcementRepository.save(announcement));
    }

    @Transactional
    public void deleteAnnouncement(Long id) {
        if (!announcementRepository.existsById(id)) {
            throw new ResourceNotFoundException("Announcement not found: " + id);
        }
        announcementRepository.deleteById(id);
    }
}
