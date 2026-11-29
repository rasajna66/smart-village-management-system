package com.village.service;

import com.village.dto.VillageInfoRequest;
import com.village.entity.VillageInformation;
import com.village.repository.VillageInformationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class VillageService {

    private final VillageInformationRepository villageRepository;

    public VillageService(VillageInformationRepository villageRepository) {
        this.villageRepository = villageRepository;
    }

    public VillageInformation getVillageInformation() {
        return villageRepository.findAll().stream().findFirst().orElseGet(() -> {
            VillageInformation empty = new VillageInformation();
            empty.setVillageName("Smart Village");
            empty.setDistrict("District");
            empty.setState("State");
            empty.setPopulation(0);
            empty.setSchools(0);
            empty.setHospitals(0);
            return empty;
        });
    }

    @Transactional
    public VillageInformation updateVillageInformation(VillageInfoRequest request) {
        VillageInformation info = villageRepository.findAll().stream().findFirst()
                .orElseGet(VillageInformation::new);
        info.setVillageName(request.villageName().trim());
        info.setDistrict(request.district().trim());
        info.setState(request.state().trim());
        info.setPopulation(request.population());
        info.setSchools(request.schools());
        info.setHospitals(request.hospitals());
        info.setWaterFacilities(request.waterFacilities());
        info.setOtherFacilities(request.otherFacilities());
        return villageRepository.save(info);
    }
}
