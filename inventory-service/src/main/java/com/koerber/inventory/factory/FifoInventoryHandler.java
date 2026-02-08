package com.koerber.inventory.factory;

import com.koerber.inventory.entity.InventoryBatch;

import java.util.ArrayList;
import java.util.List;

public class FifoInventoryHandler implements InventoryHandler {

    @Override
    public List<BatchAllocation> allocate(List<InventoryBatch> batches, int quantity) {
        List<BatchAllocation> allocations = new ArrayList<>();
        int remaining = quantity;

        for (InventoryBatch batch : batches) {
            if (remaining <= 0) break;

            int available = batch.getQuantity();
            if (available <= 0) continue;

            int toTake = Math.min(remaining, available);
            allocations.add(new BatchAllocation(batch, toTake));
            remaining -= toTake;
        }

        return allocations;
    }
}
