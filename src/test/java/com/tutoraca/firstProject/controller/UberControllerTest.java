package com.tutoraca.firstProject.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class UberControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldRegisterDriverThroughApi() throws Exception {
        mockMvc.perform(post("/api/drivers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Aman",
                                  "latitude": 12.90,
                                  "longitude": 77.59
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value("Aman"))
                .andExpect(jsonPath("$.status").value("AVAILABLE"));
    }

    @Test
    void shouldRejectDriverWithoutName() throws Exception {
        mockMvc.perform(post("/api/drivers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "",
                                  "latitude": 12.90,
                                  "longitude": 77.59
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Driver name is required"));
    }

    @Test
    void shouldRegisterRiderThroughApi() throws Exception {
        String requestBody = """
                {
                  "name": "Riya"
                }
                """;

        String responseBody = mockMvc.perform(post("/api/riders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").isNumber())
                .andReturn()
                .getResponse()
                .getContentAsString();

        JsonNode requestJson = objectMapper.readTree(requestBody);
        JsonNode responseJson = objectMapper.readTree(responseBody);

        org.junit.jupiter.api.Assertions.assertEquals(
                requestJson.get("name").asText(),
                responseJson.get("name").asText()
        );
    }

    @Test
    void shouldBookAllocateAndFetchRideThroughApi() throws Exception {
        mockMvc.perform(post("/api/drivers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Aman",
                                  "latitude": 12.90,
                                  "longitude": 77.59
                                }
                                """))
                .andExpect(status().isOk());

        String riderResponse = mockMvc.perform(post("/api/riders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Riya"
                                }
                                """))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        JsonNode riderJson = objectMapper.readTree(riderResponse);
        long riderId = riderJson.get("id").asLong();

        String rideResponse = mockMvc.perform(post("/api/rides/book")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "riderId": %d,
                                  "pickupLatitude": 12.91,
                                  "pickupLongitude": 77.60,
                                  "dropLatitude": 12.95,
                                  "dropLongitude": 77.65
                                }
                                """.formatted(riderId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("REQUESTED"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        JsonNode rideJson = objectMapper.readTree(rideResponse);
        long rideId = rideJson.get("id").asLong();

        mockMvc.perform(post("/api/rides/{rideId}/allocate", rideId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(rideId))
                .andExpect(jsonPath("$.status").value("ALLOCATED"))
                .andExpect(jsonPath("$.allocatedDriverId").isNumber());

        mockMvc.perform(get("/api/rides/{rideId}", rideId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(rideId))
                .andExpect(jsonPath("$.status").value("ALLOCATED"));
    }

    @Test
    void shouldReturnNearestDriverThroughApi() throws Exception {
        mockMvc.perform(post("/api/drivers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Far Driver",
                                  "latitude": 13.00,
                                  "longitude": 77.80
                                }
                                """))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/drivers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Near Driver",
                                  "latitude": 12.90,
                                  "longitude": 77.60
                                }
                                """))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/drivers/nearest")
                        .param("latitude", "12.91")
                        .param("longitude", "77.59"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Near Driver"))
                .andExpect(jsonPath("$.status").value("AVAILABLE"));
    }

    @Test
    void shouldReturnNotFoundForUnknownRide() throws Exception {
        mockMvc.perform(get("/api/rides/{rideId}", 999))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Ride not found: 999"));
    }

    @Test
    void shouldReturnBadRequestForRideBookingWithoutRiderId() throws Exception {
        mockMvc.perform(post("/api/rides/book")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "pickupLatitude": 12.91,
                                  "pickupLongitude": 77.60,
                                  "dropLatitude": 12.95,
                                  "dropLongitude": 77.65
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Rider id is required"));
    }
}
