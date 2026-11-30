package com.helpinghand.relief;

import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ReliefAllocatorIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void seededEndpointsReturnInitialReliefData() throws Exception {
        mockMvc.perform(get("/api/resources"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(4)));

        mockMvc.perform(get("/api/services"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(4)));

        mockMvc.perform(get("/api/emergency-contacts"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(8)));

        mockMvc.perform(get("/api/disasters/priority-queue"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(3)))
            .andExpect(jsonPath("$[0].severity", is("CRITICAL")));
    }

    @Test
    void validationAndInsufficientStockReturnCleanErrorPayloads() throws Exception {
        String invalidPayload = """
            {
              "name": "",
              "disasterType": "FLOOD",
              "location": "Assam",
              "severity": "HIGH",
              "affectedPopulation": 0
            }
            """;

        mockMvc.perform(post("/api/disasters")
                .contentType(MediaType.APPLICATION_JSON)
                .content(invalidPayload))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.validationErrors.name").exists())
            .andExpect(jsonPath("$.validationErrors.affectedPopulation").exists());

        String overRequest = """
            {
              "name": "Test Requester",
              "govtId": "Aadhar",
              "idNumber": "1234-5678",
              "date": "2026-11-30",
              "location": "Chennai",
              "amount": 9999,
              "description": "Urgent water request",
              "resource": "Water Supply",
              "severity": "CRITICAL"
            }
            """;

        mockMvc.perform(post("/api/allocations/requests")
                .contentType(MediaType.APPLICATION_JSON)
                .content(overRequest))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.status", is(409)));
    }

    @Test
    void priorityDispatchGreedyAndDijkstraEndpointsWorkEndToEnd() throws Exception {
        String requestJson = """
            {
              "name": "Asha Coordinator",
              "govtId": "Aadhar",
              "idNumber": "9988-7766",
              "date": "2026-11-30",
              "location": "Chennai",
              "amount": 20,
              "description": "Critical medical camp",
              "resource": "Water Supply",
              "severity": "CRITICAL"
            }
            """;

        mockMvc.perform(post("/api/allocations/requests")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestJson))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.status", is("PENDING")));

        mockMvc.perform(post("/api/allocations/priority-dispatch"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.processedRequests", is(1)))
            .andExpect(jsonPath("$.totalUnitsAllocated", is(20)));

        mockMvc.perform(post("/api/allocations/undo"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.reverted", is(true)));

        String greedyJson = """
            {
              "resourceName": "Food Distribution",
              "maxSupplyToUse": 60,
              "zones": [
                {"zoneName": "Chennai", "severity": "CRITICAL", "victimsCount": 500, "neededUnits": 40},
                {"zoneName": "Mumbai", "severity": "HIGH", "victimsCount": 300, "neededUnits": 40}
              ]
            }
            """;

        mockMvc.perform(post("/api/allocations/greedy-distribute")
                .contentType(MediaType.APPLICATION_JSON)
                .content(greedyJson))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalAllocated", is(60)))
            .andExpect(jsonPath("$.totalUnfulfilled", is(20)));

        mockMvc.perform(get("/api/routes/shortest")
                .param("from", "Delhi")
                .param("to", "Chennai"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalDistance", greaterThan(0.0)))
            .andExpect(jsonPath("$.path[0]", is("Delhi")));
    }

    @Test
    void authLoginSupportsSeededDefaultUser() throws Exception {
        String loginJson = """
            {
              "email": "disasterrelief@gmail.com",
              "password": "7391@Piyush12"
            }
            """;

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(loginJson))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.firstName", is("Piyush")));
    }
}
