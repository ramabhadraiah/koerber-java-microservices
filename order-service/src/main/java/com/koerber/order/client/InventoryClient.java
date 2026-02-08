package com.koerber.order.client;

import com.koerber.order.client.dto.InventoryUpdateRequest;
import com.koerber.order.client.dto.InventoryUpdateResult;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

@Component
@RequiredArgsConstructor
public class InventoryClient {

    private final WebClient.Builder webClientBuilder;

    @Value("${inventory.service.url:http://localhost:8081}")
    private String inventoryServiceUrl;

    public InventoryUpdateResult updateInventory(InventoryUpdateRequest request) {
        try {
            return webClientBuilder.build()
                    .post()
                    .uri(inventoryServiceUrl + "/inventory/update")
                    .bodyValue(request)
                    .retrieve()
                    .bodyToMono(InventoryUpdateResult.class)
                    .block();
        } catch (WebClientResponseException e) {
            return InventoryUpdateResult.builder()
                    .success(false)
                    .message("Inventory service error: " + e.getMessage())
                    .build();
        }
    }
}
