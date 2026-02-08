package com.koerber.order.client.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InventoryUpdateResult {

    private boolean success;
    private String message;
    private String productName;
    private List<Long> reservedFromBatchIds;
}
