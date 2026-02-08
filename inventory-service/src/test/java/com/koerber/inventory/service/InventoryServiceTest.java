package com.koerber.inventory.service;

import com.koerber.inventory.dto.InventoryResponse;
import com.koerber.inventory.dto.InventoryUpdateRequest;
import com.koerber.inventory.dto.InventoryUpdateResult;
import com.koerber.inventory.entity.InventoryBatch;
import com.koerber.inventory.factory.InventoryHandlerFactory;
import com.koerber.inventory.repository.InventoryBatchRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InventoryServiceTest {

    @Mock
    private InventoryBatchRepository repository;

    private InventoryService inventoryService;

    @BeforeEach
    void setUp() {
        inventoryService = new InventoryService(repository, new InventoryHandlerFactory());
    }

    @Test
    void getInventoryByProductId_returnsBatchesSortedByExpiry() {
        List<InventoryBatch> batches = Arrays.asList(
                createBatch(2L, 1001L, "Laptop", 50, LocalDate.of(2025, 12, 31)),
                createBatch(1L, 1001L, "Laptop", 30, LocalDate.of(2026, 3, 15))
        );
        when(repository.findByProductIdOrderByExpiryDateAsc(1001L)).thenReturn(batches);

        InventoryResponse response = inventoryService.getInventoryByProductId(1001L);

        assertNotNull(response);
        assertEquals(1001L, response.getProductId());
        assertEquals("Laptop", response.getProductName());
        assertEquals(2, response.getBatches().size());
        assertEquals(2L, response.getBatches().get(0).getBatchId());
        assertEquals(50, response.getBatches().get(0).getQuantity());
        assertEquals("2025-12-31", response.getBatches().get(0).getExpiryDate());
    }

    @Test
    void getInventoryByProductId_emptyBatches_returnsEmptyResponse() {
        when(repository.findByProductIdOrderByExpiryDateAsc(9999L)).thenReturn(List.of());

        InventoryResponse response = inventoryService.getInventoryByProductId(9999L);

        assertNotNull(response);
        assertEquals(9999L, response.getProductId());
        assertNull(response.getProductName());
        assertTrue(response.getBatches().isEmpty());
    }

    @Test
    void updateInventory_success_deductsFromBatches() {
        List<InventoryBatch> batches = Arrays.asList(
                createBatch(1L, 1001L, "Laptop", 20, LocalDate.of(2025, 12, 31)),
                createBatch(2L, 1001L, "Laptop", 50, LocalDate.of(2026, 3, 15))
        );
        when(repository.findByProductIdOrderByExpiryDateAsc(1001L)).thenReturn(batches);
        when(repository.save(any(InventoryBatch.class))).thenAnswer(i -> i.getArgument(0));

        InventoryUpdateRequest request = new InventoryUpdateRequest(1001L, "Laptop", 25, null);
        InventoryUpdateResult result = inventoryService.updateInventory(request);

        assertTrue(result.isSuccess());
        assertEquals(2, result.getReservedFromBatchIds().size());
        verify(repository, times(2)).save(any(InventoryBatch.class));
    }

    @Test
    void updateInventory_insufficientStock_returnsFailure() {
        List<InventoryBatch> batches = List.of(
                createBatch(1L, 1001L, "Laptop", 5, LocalDate.of(2025, 12, 31))
        );
        when(repository.findByProductIdOrderByExpiryDateAsc(1001L)).thenReturn(batches);

        InventoryUpdateRequest request = new InventoryUpdateRequest(1001L, "Laptop", 10, null);
        InventoryUpdateResult result = inventoryService.updateInventory(request);

        assertFalse(result.isSuccess());
        assertTrue(result.getMessage().contains("Insufficient inventory"));
        verify(repository, never()).save(any(InventoryBatch.class));
    }

    @Test
    void updateInventory_productNotFound_returnsFailure() {
        when(repository.findByProductIdOrderByExpiryDateAsc(9999L)).thenReturn(List.of());

        InventoryUpdateRequest request = new InventoryUpdateRequest(9999L, null, 5, null);
        InventoryUpdateResult result = inventoryService.updateInventory(request);

        assertFalse(result.isSuccess());
        assertTrue(result.getMessage().contains("Product not found"));
    }

    private InventoryBatch createBatch(Long id, Long productId, String productName, int quantity, LocalDate expiryDate) {
        InventoryBatch batch = new InventoryBatch();
        batch.setId(id);
        batch.setProductId(productId);
        batch.setProductName(productName);
        batch.setQuantity(quantity);
        batch.setExpiryDate(expiryDate);
        return batch;
    }
}
