package com.koerber.inventory.factory;

import com.koerber.inventory.entity.InventoryBatch;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BatchAllocation {
    private InventoryBatch batch;
    private int quantityToDeduct;
}
