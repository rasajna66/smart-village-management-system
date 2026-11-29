package com.village.config;

import com.village.entity.*;
import com.village.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final VillageInformationRepository villageRepository;
    private final SchemeRepository schemeRepository;
    private final AnnouncementRepository announcementRepository;
    private final ComplaintRepository complaintRepository;
    private final ComplaintUpdateRepository complaintUpdateRepository;
    private final FeedbackRepository feedbackRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(
            UserRepository userRepository,
            VillageInformationRepository villageRepository,
            SchemeRepository schemeRepository,
            AnnouncementRepository announcementRepository,
            ComplaintRepository complaintRepository,
            ComplaintUpdateRepository complaintUpdateRepository,
            FeedbackRepository feedbackRepository,
            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.villageRepository = villageRepository;
        this.schemeRepository = schemeRepository;
        this.announcementRepository = announcementRepository;
        this.complaintRepository = complaintRepository;
        this.complaintUpdateRepository = complaintUpdateRepository;
        this.feedbackRepository = feedbackRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return;
        }

        User admin = new User();
        admin.setName("Sarpanch Rajeshwari Devi");
        admin.setEmail("admin@smartvillage.in");
        admin.setPhone("9876500001");
        admin.setAddress("Gram Panchayat Office, Ward 1, Ramapuram");
        admin.setPassword(passwordEncoder.encode("Admin@123"));
        admin.setRole(Role.ADMIN);
        admin = userRepository.save(admin);

        User citizen1 = new User();
        citizen1.setName("Ramesh Kumar");
        citizen1.setEmail("citizen@smartvillage.in");
        citizen1.setPhone("9876543210");
        citizen1.setAddress("House 14, Main Bazaar Road, Ward 3");
        citizen1.setPassword(passwordEncoder.encode("Citizen@123"));
        citizen1.setRole(Role.CITIZEN);
        citizen1 = userRepository.save(citizen1);

        User citizen2 = new User();
        citizen2.setName("Lakshmi Narayana");
        citizen2.setEmail("lakshmi@smartvillage.in");
        citizen2.setPhone("9876543211");
        citizen2.setAddress("Near ZP High School, Ward 5");
        citizen2.setPassword(passwordEncoder.encode("Citizen@123"));
        citizen2.setRole(Role.CITIZEN);
        citizen2 = userRepository.save(citizen2);

        if (villageRepository.count() == 0) {
            VillageInformation village = new VillageInformation();
            village.setVillageName("Ramapuram Gram Panchayat");
            village.setDistrict("Guntur");
            village.setState("Andhra Pradesh");
            village.setPopulation(4850);
            village.setSchools(4);
            village.setHospitals(2);
            village.setWaterFacilities("2 Overhead Water Tanks (1,50,000 L), 18 Public Handpumps, RO Drinking Water Plant near Panchayat Office, Jal Jeevan Tap Connections in 820 households.");
            village.setOtherFacilities("12 km Cement Concrete Internal Roads, Solar LED Streetlights (160 poles), Rythu Bharosa Kendra, Digital Village Secretariat (Grama Sachivalayam), Anganwadi Centers (3), Community Hall.");
            villageRepository.save(village);
        }

        if (schemeRepository.count() == 0) {
            Scheme s1 = new Scheme();
            s1.setSchemeName("PM-KISAN Samman Nidhi");
            s1.setDescription("Direct income support of Rs. 6,000 per year in three equal installments to eligible landholding farmer families.");
            s1.setEligibility("Small and marginal farmer families with cultivable land records registered in village revenue records.");
            s1.setRequiredDocuments("Aadhaar Card, Land Pattadar Passbook, Bank Passbook linked with Aadhaar, Mobile Number");
            s1.setApplicationLink("https://pmkisan.gov.in/");

            Scheme s2 = new Scheme();
            s2.setSchemeName("Jal Jeevan Mission (Har Ghar Jal)");
            s2.setDescription("Provides safe and adequate drinking water through individual household tap connections across rural households.");
            s2.setEligibility("All permanent rural households in the Gram Panchayat without an active piped tap water connection.");
            s2.setRequiredDocuments("Aadhaar Card, Ration Card / Residence Proof, House Tax Receipt");
            s2.setApplicationLink("https://jaljeevanmission.gov.in/");

            Scheme s3 = new Scheme();
            s3.setSchemeName("Pradhan Mantri Awas Yojana – Gramin");
            s3.setDescription("Financial assistance for construction of pucca houses with basic amenities for houseless or kutcha-house rural families.");
            s3.setEligibility("Rural families listed in SECC-2011 / Awaas+ survey living in kutcha or dilapidated dwellings.");
            s3.setRequiredDocuments("Aadhaar Card, Job Card (MGNREGA), Bank Account Details, Income & Residence Certificate");
            s3.setApplicationLink("https://pmayg.nic.in/");

            Scheme s4 = new Scheme();
            s4.setSchemeName("MGNREGA Rural Employment Guarantee");
            s4.setDescription("Guarantees at least 100 days of wage employment per financial year to every rural household whose adult members volunteer for unskilled manual work.");
            s4.setEligibility("Adult members (18+ years) of any rural household residing in the Gram Panchayat.");
            s4.setRequiredDocuments("Aadhaar Card, Passport Size Photo, Bank Passbook, Residence Proof");
            s4.setApplicationLink("https://nrega.nic.in/");

            Scheme s5 = new Scheme();
            s5.setSchemeName("Swachh Bharat Mission – Gramin");
            s5.setDescription("Incentive of Rs. 12,000 for construction of Individual Household Latrines (IHHL) and community solid/liquid waste management.");
            s5.setEligibility("Rural BPL households and identified APL families lacking sanitary toilet facilities.");
            s5.setRequiredDocuments("Aadhaar Card, Bank Account Passbook, Photograph of site");
            s5.setApplicationLink("https://swachhbharatmission.ddws.gov.in/");

            schemeRepository.saveAll(List.of(s1, s2, s3, s4, s5));
        }

        if (announcementRepository.count() == 0) {
            Announcement a1 = new Announcement();
            a1.setTitle("Monthly Gram Sabha Meeting");
            a1.setDescription("All villagers are invited to attend the Monthly Gram Sabha at the Panchayat Bhavan at 10:00 AM to review drinking water pipeline expansion and Ward 4 drainage works.");
            a1.setAnnouncementDate(LocalDate.now().plusDays(3));
            a1.setCreatedBy(admin);

            Announcement a2 = new Announcement();
            a2.setTitle("Free General Health & Eye Screening Camp");
            a2.setDescription("Primary Health Center doctors will conduct free BP, sugar, eye checkups, and distribute essential medicines at ZP High School grounds from 9:00 AM to 2:00 PM.");
            a2.setAnnouncementDate(LocalDate.now().plusDays(7));
            a2.setCreatedBy(admin);

            Announcement a3 = new Announcement();
            a3.setTitle("Overhead Tank Cleaning & Water Supply Schedule");
            a3.setDescription("Ward 1 and Ward 2 overhead water tank chlorination and cleaning is scheduled on Saturday morning. Morning water supply will resume at 4:00 PM.");
            a3.setAnnouncementDate(LocalDate.now().plusDays(1));
            a3.setCreatedBy(admin);

            Announcement a4 = new Announcement();
            a4.setTitle("Kharif Crop Insurance & e-KYC Camp");
            a4.setDescription("Farmers can complete PM-KISAN e-KYC and crop insurance registration at Rythu Bharosa Kendra this week. Bring Aadhaar and Land Passbook.");
            a4.setAnnouncementDate(LocalDate.now().minusDays(2));
            a4.setCreatedBy(admin);

            announcementRepository.saveAll(List.of(a1, a2, a3, a4));
        }

        if (complaintRepository.count() == 0) {
            Complaint c1 = new Complaint();
            c1.setUser(citizen1);
            c1.setTitle("Drinking water pipeline leakage near Ward 3 temple");
            c1.setDescription("Main supply pipe has a joint crack causing water wastage and low pressure for 20 houses.");
            c1.setCategory("Drinking Water");
            c1.setLocation("Ward 3, Near Ramalayam Temple");
            c1.setStatus(ComplaintStatus.RESOLVED);
            c1 = complaintRepository.save(c1);

            saveUpdate(c1, citizen1, null, ComplaintStatus.PENDING, "Complaint registered by citizen.");
            saveUpdate(c1, admin, ComplaintStatus.PENDING, ComplaintStatus.IN_PROGRESS, "Plumbing team inspected the valve and ordered replacement collar.");
            saveUpdate(c1, admin, ComplaintStatus.IN_PROGRESS, ComplaintStatus.RESOLVED, "Leakage sealed and water pressure restored to normal.");

            Feedback fb1 = new Feedback();
            fb1.setComplaint(c1);
            fb1.setUser(citizen1);
            fb1.setRating(5);
            fb1.setComments("Prompt action by Panchayat waterworks team within 48 hours!");
            feedbackRepository.save(fb1);

            Complaint c2 = new Complaint();
            c2.setUser(citizen1);
            c2.setTitle("Two solar streetlights not working on School Road");
            c2.setDescription("Poles #14 and #15 stay dark after sunset, making evening commute unsafe for students and elders.");
            c2.setCategory("Streetlights");
            c2.setLocation("Ward 5, ZP High School Road");
            c2.setStatus(ComplaintStatus.IN_PROGRESS);
            c2 = complaintRepository.save(c2);

            saveUpdate(c2, citizen1, null, ComplaintStatus.PENDING, "Complaint registered by citizen.");
            saveUpdate(c2, admin, ComplaintStatus.PENDING, ComplaintStatus.IN_PROGRESS, "Electrician assigned; battery replacement scheduled tomorrow.");

            Complaint c3 = new Complaint();
            c3.setUser(citizen2);
            c3.setTitle("Blocked stormwater drain overflowing near Milk Dairy");
            c3.setDescription("Silt and plastic waste clogged the side drain, causing stagnant water near the bus stop.");
            c3.setCategory("Drainage & Sanitation");
            c3.setLocation("Ward 2, Milk Collection Center");
            c3.setStatus(ComplaintStatus.PENDING);
            c3 = complaintRepository.save(c3);

            saveUpdate(c3, citizen2, null, ComplaintStatus.PENDING, "Complaint registered by citizen.");

            Complaint c4 = new Complaint();
            c4.setUser(citizen2);
            c4.setTitle("Potholes on Panchayat Link Road");
            c4.setDescription("Heavy tractor movement damaged a 30-meter stretch near the irrigation canal culvert.");
            c4.setCategory("Roads");
            c4.setLocation("East Canal Link Road, Ward 6");
            c4.setStatus(ComplaintStatus.PENDING);
            c4 = complaintRepository.save(c4);

            saveUpdate(c4, citizen2, null, ComplaintStatus.PENDING, "Complaint registered by citizen.");
        }
    }

    private void saveUpdate(Complaint c, User actor, ComplaintStatus oldStatus, ComplaintStatus newStatus, String remarks) {
        ComplaintUpdate u = new ComplaintUpdate();
        u.setComplaint(c);
        u.setUpdatedBy(actor);
        u.setOldStatus(oldStatus);
        u.setNewStatus(newStatus);
        u.setRemarks(remarks);
        complaintUpdateRepository.save(u);
    }
}
