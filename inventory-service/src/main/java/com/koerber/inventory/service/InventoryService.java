package com.koerber.inventory.service;

import com.koerber.inventory.dto.*;
import com.koerber.inventory.entity.InventoryBatch;
import com.koerber.inventory.factory.BatchAllocation;
import com.koerber.inventory.factory.InventoryHandler;
import com.koerber.inventory.factory.InventoryHandlerFactory;
import com.koerber.inventory.repository.InventoryBatchRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class InventoryService {

    private final InventoryBatchRepository repository;
    private final InventoryHandlerFactory handlerFactory;

    public InventoryResponse getInventoryByProductId(Long productId) {
        List<InventoryBatch> batches = repository.findByProductIdOrderByExpiryDateAsc(productId);

        if (batches.isEmpty()) {
            return InventoryResponse.builder()
                    .productId(productId)
                    .productName(null)
                    .batches(List.of())
                    .build();
        }

        String productName = batches.get(0).getProductName();
        List<InventoryResponse.BatchInfo> batchInfos = batches.stream()
                .map(b -> InventoryResponse.BatchInfo.builder()
                        .batchId(b.getId())
                        .quantity(b.getQuantity())
                        .expiryDate(b.getExpiryDate().toString())
                        .build())
                .collect(Collectors.toList());

        return InventoryResponse.builder()
                .productId(productId)
                .productName(productName)
                .batches(batchInfos)
                .build();
    }

    @Transactional
    public InventoryUpdateResult updateInventory(InventoryUpdateRequest request) {
        List<InventoryBatch> batches = repository.findByProductIdOrderByExpiryDateAsc(request.getProductId());

        if (batches.isEmpty()) {
            return InventoryUpdateResult.builder()
                    .success(false)
                    .message("Product not found")
                    .productName(null)
                    .reservedFromBatchIds(List.of())
                    .build();
        }

        String productName = batches.get(0).getProductName();
        int totalAvailable = batches.stream().mapToInt(InventoryBatch::getQuantity).sum();
        if (totalAvailable < request.getQuantity()) {
            return InventoryUpdateResult.builder()
                    .success(false)
                    .message("Insufficient inventory. Available: " + totalAvailable)
                    .productName(productName)
                    .reservedFromBatchIds(List.of())
                    .build();
        }

        InventoryHandler handler = handlerFactory.getHandler();
        List<BatchAllocation> allocations = handler.allocate(batches, request.getQuantity());

        List<Long> reservedBatchIds = allocations.stream()
                .map(a -> a.getBatch().getId())
                .collect(Collectors.toList());

        for (BatchAllocation allocation : allocations) {
            InventoryBatch batch = allocation.getBatch();
            batch.setQuantity(batch.getQuantity() - allocation.getQuantityToDeduct());
            repository.save(batch);
        }

        return InventoryUpdateResult.builder()
                .success(true)
                .message("Inventory updated successfully")
                .productName(productName)
                .reservedFromBatchIds(reservedBatchIds)
                .build();
    }

    public AvailabilityResponse checkAvailability(Long productId, int quantity) {
        List<InventoryBatch> batches = repository.findByProductIdOrderByExpiryDateAsc(productId);
        int total = batches.stream().mapToInt(InventoryBatch::getQuantity).sum();
        String productName = batches.isEmpty() ? null : batches.get(0).getProductName();

        return AvailabilityResponse.builder()
                .available(total >= quantity)
                .productName(productName)
                .totalQuantity(total)
                .build();
    }
}
