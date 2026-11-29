package com.village;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SmartVillageIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void fullEndToEndWorkflow() throws Exception {
        // 1. Public health, API index, missing resource, and seeded village/schemes/announcements
        mockMvc.perform(get("/api"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.endpoints", hasSize(greaterThanOrEqualTo(10))));

        mockMvc.perform(get("/nonexistent-asset.png").accept(MediaType.IMAGE_PNG))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));

        mockMvc.perform(get("/api/village"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.villageName").isNotEmpty());

        mockMvc.perform(get("/api/schemes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(5))));

        mockMvc.perform(get("/api/announcements"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(4))));

        // 2. Register a new citizen
        String regPayload = """
                {
                  "name": "Test Villager",
                  "email": "testvillager@example.com",
                  "phone": "9876543299",
                  "address": "Ward 4, Main Street",
                  "password": "Password@123"
                }
                """;
        MvcResult regResult = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(regPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.user.role").value("CITIZEN"))
                .andReturn();

        JsonNode regJson = objectMapper.readTree(regResult.getResponse().getContentAsString());
        String citizenToken = regJson.get("token").asText();

        // 3. Citizen cannot access admin dashboard
        mockMvc.perform(get("/api/admin/dashboard")
                        .header("Authorization", "Bearer " + citizenToken))
                .andExpect(status().isForbidden());

        // 4. Citizen submits a complaint
        String complaintPayload = """
                {
                  "title": "Handpump repair needed",
                  "description": "Public handpump near Ward 4 school is jammed.",
                  "category": "Drinking Water",
                  "location": "Ward 4, Primary School"
                }
                """;
        MvcResult complaintRes = mockMvc.perform(post("/api/complaints")
                        .header("Authorization", "Bearer " + citizenToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(complaintPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.updates", hasSize(1)))
                .andReturn();

        long complaintId = objectMapper.readTree(complaintRes.getResponse().getContentAsString())
                .get("complaintId").asLong();

        // 4b. Citizen updates own PENDING complaint
        String updateOwnPayload = """
                {
                  "title": "Handpump repair needed urgently",
                  "description": "Public handpump near Ward 4 school is jammed and leaking.",
                  "category": "Drinking Water",
                  "location": "Ward 4, Primary School Gate"
                }
                """;
        mockMvc.perform(put("/api/complaints/" + complaintId)
                        .header("Authorization", "Bearer " + citizenToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateOwnPayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Handpump repair needed urgently"));

        // 5. Citizen fetches own complaints
        mockMvc.perform(get("/api/complaints/my")
                        .header("Authorization", "Bearer " + citizenToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].complaintId").value(complaintId));

        // 6. Admin logs in
        String adminLogin = """
                {
                  "email": "admin@smartvillage.in",
                  "password": "Admin@123"
                }
                """;
        MvcResult adminRes = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(adminLogin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user.role").value("ADMIN"))
                .andReturn();
        String adminToken = objectMapper.readTree(adminRes.getResponse().getContentAsString())
                .get("token").asText();

        // 7. Admin views dashboard stats
        mockMvc.perform(get("/api/admin/dashboard")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalComplaints", greaterThanOrEqualTo(5)));

        // 8. Admin resolves complaint
        String statusUpdate = """
                {
                  "status": "RESOLVED",
                  "remarks": "Handpump piston replaced and tested."
                }
                """;
        mockMvc.perform(put("/api/complaints/" + complaintId + "/status")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(statusUpdate))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("RESOLVED"))
                .andExpect(jsonPath("$.updates", hasSize(2)));

        // 9. Citizen submits feedback
        String feedbackPayload = """
                {
                  "complaintId": %d,
                  "rating": 5,
                  "comments": "Fast repair!"
                }
                """.formatted(complaintId);
        mockMvc.perform(post("/api/feedback")
                        .header("Authorization", "Bearer " + citizenToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(feedbackPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.rating").value(5));
    }
}
