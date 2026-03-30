package com.warehouse.hub;

import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class WarehouseEwmPocFlowTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @Order(1)
    void stockCheckReturnsBelowThresholdForLowStockMaterial() throws Exception {
        mockMvc.perform(post("/api/ewm/stock-check")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  \"materialId\": \"MAT-1000\"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.materialId").value("MAT-1000"))
                .andExpect(jsonPath("$.belowThreshold").value(true));
    }

    @Test
    @Order(2)
    void taskUpdateCompletesPendingTask() throws Exception {
        mockMvc.perform(post("/api/ewm/task-update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  \"taskId\": 1,
                                  \"robotId\": \"RB-01\"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.status").value("COMPLETED"));
    }

    @Test
    @Order(3)
    void exceptionEndpointEscalatesBlockageWithConflictStatus() throws Exception {
        mockMvc.perform(post("/api/ewm/exception")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  \"robotId\": \"RB-01\",
                                  \"binLocation\": \"BIN-A1-01\",
                                  \"reason\": \"Physical Blockage\"
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("WAREHOUSE_BLOCKAGE"))
                .andExpect(jsonPath("$.robotId").value("RB-01"))
                .andExpect(jsonPath("$.binLocation").value("BIN-A1-01"));
    }
}
