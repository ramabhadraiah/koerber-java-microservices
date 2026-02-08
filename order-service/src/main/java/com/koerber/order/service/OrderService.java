package com.koerber.order.service;

import com.koerber.order.client.InventoryClient;
import com.koerber.order.client.dto.InventoryUpdateRequest;
import com.koerber.order.client.dto.InventoryUpdateResult;
import com.koerber.order.dto.OrderRequest;
import com.koerber.order.dto.OrderResponse;
import com.koerber.order.entity.Order;
import com.koerber.order.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final InventoryClient inventoryClient;

    @Transactional
    public OrderResponse placeOrder(OrderRequest request) {
        InventoryUpdateRequest updateRequest = new InventoryUpdateRequest(
                request.getProductId(),
                request.getQuantity()
        );

        InventoryUpdateResult inventoryResult = inventoryClient.updateInventory(updateRequest);

        if (!inventoryResult.isSuccess()) {
            return OrderResponse.builder()
                    .productId(request.getProductId())
                    .productName(null)
                    .quantity(request.getQuantity())
                    .status("FAILED")
                    .reservedFromBatchIds(List.of())
                    .message("Order failed: " + inventoryResult.getMessage())
                    .build();
        }

        Order order = Order.builder()
                .productId(request.getProductId())
                .productName(inventoryResult.getProductName())
                .quantity(request.getQuantity())
                .status(Order.OrderStatus.PLACED)
                .orderDate(LocalDate.now())
                .build();

        order = orderRepository.save(order);

        return OrderResponse.builder()
                .orderId(order.getId())
                .productId(order.getProductId())
                .productName(order.getProductName())
                .quantity(order.getQuantity())
                .status(order.getStatus().name())
                .reservedFromBatchIds(inventoryResult.getReservedFromBatchIds())
                .message("Order placed. Inventory reserved.")
                .build();
    }
}
