package com.village.repository;

import com.village.entity.ComplaintUpdate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ComplaintUpdateRepository extends JpaRepository<ComplaintUpdate, Long> {
    List<ComplaintUpdate> findByComplaintComplaintIdOrderByUpdatedAtAsc(Long complaintId);
}
