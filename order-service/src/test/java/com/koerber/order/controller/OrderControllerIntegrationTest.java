package com.koerber.order.controller;

import com.koerber.order.client.InventoryClient;
import com.koerber.order.client.dto.InventoryUpdateResult;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class OrderControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private InventoryClient inventoryClient;

    @Test
    void placeOrder_inventoryAvailable_returnsOrderResponse() throws Exception {
        when(inventoryClient.updateInventory(any())).thenReturn(
                InventoryUpdateResult.builder()
                        .success(true)
                        .productName("Smartphone")
                        .reservedFromBatchIds(List.of(9L))
                        .build()
        );

        String requestBody = """
                {
                    "productId": 1002,
                    "quantity": 3
                }
                """;

        mockMvc.perform(post("/order")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.productId").value(1002))
                .andExpect(jsonPath("$.productName").value("Smartphone"))
                .andExpect(jsonPath("$.quantity").value(3))
                .andExpect(jsonPath("$.status").value("PLACED"))
                .andExpect(jsonPath("$.reservedFromBatchIds").isArray())
                .andExpect(jsonPath("$.message").value("Order placed. Inventory reserved."));
    }

    @Test
    void placeOrder_inventoryUnavailable_returnsFailedResponse() throws Exception {
        when(inventoryClient.updateInventory(any())).thenReturn(
                InventoryUpdateResult.builder()
                        .success(false)
                        .message("Insufficient inventory. Available: 10")
                        .build()
        );

        String requestBody = """
                {
                    "productId": 1002,
                    "quantity": 100
                }
                """;

        mockMvc.perform(post("/order")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("FAILED"))
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("Order failed")));
    }
}
