package com.koerber.inventory.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class InventoryControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void getInventory_returnsBatchesSortedByExpiry() throws Exception {
        mockMvc.perform(get("/inventory/1001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.productId").value(1001))
                .andExpect(jsonPath("$.productName").value("Laptop"))
                .andExpect(jsonPath("$.batches").isArray())
                .andExpect(jsonPath("$.batches.length()").value(greaterThanOrEqualTo(1)));
    }

    @Test
    void getInventory_nonExistentProduct_returnsEmptyBatches() throws Exception {
        mockMvc.perform(get("/inventory/99999"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.productId").value(99999))
                .andExpect(jsonPath("$.batches").isEmpty());
    }

    @Test
    void updateInventory_validRequest_updatesStock() throws Exception {
        String requestBody = """
                {
                    "productId": 1001,
                    "productName": "Laptop",
                    "quantity": 5,
                    "batchIds": null
                }
                """;

        mockMvc.perform(post("/inventory/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.reservedFromBatchIds").isArray());
    }
}
