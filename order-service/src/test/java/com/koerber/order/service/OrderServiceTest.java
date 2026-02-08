package com.koerber.order.service;

import com.koerber.order.client.InventoryClient;
import com.koerber.order.client.dto.InventoryUpdateResult;
import com.koerber.order.dto.OrderRequest;
import com.koerber.order.dto.OrderResponse;
import com.koerber.order.entity.Order;
import com.koerber.order.repository.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private InventoryClient inventoryClient;

    private OrderService orderService;

    @BeforeEach
    void setUp() {
        orderService = new OrderService(orderRepository, inventoryClient);
    }

    @Test
    void placeOrder_inventoryAvailable_createsOrder() {
        OrderRequest request = new OrderRequest(1002L, 3);
        InventoryUpdateResult inventoryResult = InventoryUpdateResult.builder()
                .success(true)
                .productName("Smartphone")
                .reservedFromBatchIds(List.of(9L))
                .build();

        Order savedOrder = Order.builder()
                .id(5012L)
                .productId(1002L)
                .productName("Smartphone")
                .quantity(3)
                .status(Order.OrderStatus.PLACED)
                .build();

        when(inventoryClient.updateInventory(any())).thenReturn(inventoryResult);
        when(orderRepository.save(any(Order.class))).thenReturn(savedOrder);

        OrderResponse response = orderService.placeOrder(request);

        assertNotNull(response);
        assertEquals(5012L, response.getOrderId());
        assertEquals(1002L, response.getProductId());
        assertEquals("Smartphone", response.getProductName());
        assertEquals(3, response.getQuantity());
        assertEquals("PLACED", response.getStatus());
        assertEquals(List.of(9L), response.getReservedFromBatchIds());
        verify(orderRepository).save(any(Order.class));
    }

    @Test
    void placeOrder_inventoryUnavailable_returnsFailure() {
        OrderRequest request = new OrderRequest(1002L, 1000);
        InventoryUpdateResult inventoryResult = InventoryUpdateResult.builder()
                .success(false)
                .message("Insufficient inventory. Available: 112")
                .build();

        when(inventoryClient.updateInventory(any())).thenReturn(inventoryResult);

        OrderResponse response = orderService.placeOrder(request);

        assertNull(response.getOrderId());
        assertEquals("FAILED", response.getStatus());
        assertTrue(response.getMessage().contains("Order failed"));
        verify(orderRepository, never()).save(any(Order.class));
    }
}
