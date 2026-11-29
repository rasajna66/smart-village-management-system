package com.village.repository;

import com.village.entity.Feedback;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface FeedbackRepository extends JpaRepository<Feedback, Long> {
    Optional<Feedback> findByComplaintComplaintId(Long complaintId);
    boolean existsByComplaintComplaintId(Long complaintId);
}
