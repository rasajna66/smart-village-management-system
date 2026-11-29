package com.village.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "village_information")
public class VillageInformation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "village_id")
    private Long villageId;

    @Column(name = "village_name", nullable = false, length = 100)
    private String villageName;

    @Column(nullable = false, length = 100)
    private String district;

    @Column(nullable = false, length = 100)
    private String state;

    @Column(nullable = false)
    private Integer population;

    @Column(nullable = false)
    private Integer schools;

    @Column(nullable = false)
    private Integer hospitals;

    @Column(name = "water_facilities", columnDefinition = "TEXT")
    private String waterFacilities;

    @Column(name = "other_facilities", columnDefinition = "TEXT")
    private String otherFacilities;

    public Long getVillageId() { return villageId; }
    public void setVillageId(Long villageId) { this.villageId = villageId; }

    public String getVillageName() { return villageName; }
    public void setVillageName(String villageName) { this.villageName = villageName; }

    public String getDistrict() { return district; }
    public void setDistrict(String district) { this.district = district; }

    public String getState() { return state; }
    public void setState(String state) { this.state = state; }

    public Integer getPopulation() { return population; }
    public void setPopulation(Integer population) { this.population = population; }

    public Integer getSchools() { return schools; }
    public void setSchools(Integer schools) { this.schools = schools; }

    public Integer getHospitals() { return hospitals; }
    public void setHospitals(Integer hospitals) { this.hospitals = hospitals; }

    public String getWaterFacilities() { return waterFacilities; }
    public void setWaterFacilities(String waterFacilities) { this.waterFacilities = waterFacilities; }

    public String getOtherFacilities() { return otherFacilities; }
    public void setOtherFacilities(String otherFacilities) { this.otherFacilities = otherFacilities; }
}
