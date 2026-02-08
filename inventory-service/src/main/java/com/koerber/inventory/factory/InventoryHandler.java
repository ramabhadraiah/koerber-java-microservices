package com.koerber.inventory.factory;

import com.koerber.inventory.entity.InventoryBatch;

import java.util.List;

public interface InventoryHandler {

    List<BatchAllocation> allocate(List<InventoryBatch> batches, int quantity);
}
