package com.koerber.inventory.factory;

import com.koerber.inventory.entity.InventoryBatch;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FifoInventoryHandlerTest {

    private final FifoInventoryHandler handler = new FifoInventoryHandler();

    @Test
    void allocate_usesBatchesInOrder() {
        List<InventoryBatch> batches = List.of(
                createBatch(2L, 50, LocalDate.of(2026, 3, 1)),
                createBatch(1L, 100, LocalDate.of(2026, 6, 1)),
                createBatch(3L, 30, LocalDate.of(2026, 9, 1))
        );

        List<BatchAllocation> allocations = handler.allocate(batches, 60);

        assertEquals(2, allocations.size());
        assertEquals(2L, allocations.get(0).getBatch().getId());
        assertEquals(50, allocations.get(0).getQuantityToDeduct());
        assertEquals(1L, allocations.get(1).getBatch().getId());
        assertEquals(10, allocations.get(1).getQuantityToDeduct());
    }

    @Test
    void allocate_singleBatchSufficient_returnsOneAllocation() {
        List<InventoryBatch> batches = List.of(
                createBatch(1L, 100, LocalDate.of(2026, 6, 1))
        );

        List<BatchAllocation> allocations = handler.allocate(batches, 25);

        assertEquals(1, allocations.size());
        assertEquals(25, allocations.get(0).getQuantityToDeduct());
    }

    @Test
    void allocate_emptyBatches_returnsEmpty() {
        List<BatchAllocation> allocations = handler.allocate(List.of(), 10);

        assertTrue(allocations.isEmpty());
    }

    private InventoryBatch createBatch(Long id, int quantity, LocalDate expiry) {
        InventoryBatch batch = new InventoryBatch();
        batch.setId(id);
        batch.setProductId(1001L);
        batch.setProductName("Product");
        batch.setQuantity(quantity);
        batch.setExpiryDate(expiry);
        return batch;
    }
}
