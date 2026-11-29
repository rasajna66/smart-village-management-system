package com.village.repository;

import com.village.entity.VillageInformation;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VillageInformationRepository extends JpaRepository<VillageInformation, Long> {
}
