package com.mfpe.service;

import com.mfpe.exception.OrderNotFoundException;
import com.mfpe.model.entity.Order;
import com.mfpe.model.enums.OrderStatus;
import com.mfpe.model.vo.OrderId;
import com.mfpe.port.out.FindOrderByIdPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GetOrderByIdServiceTest {

    @Mock
    private FindOrderByIdPort findOrderByIdPort;

    @InjectMocks
    private GetOrderByIdService getOrderByIdService;

    @Test
    void should_return_order_when_found_by_id() {
        // Arrange
        String orderIdStr = "550e8400-e29b-41d4-a716-446655440000";
        OrderId orderId = OrderId.of(orderIdStr);
        Order order = Order.reconstitute(orderId, "customer-1", OrderStatus.PENDING,
                null, LocalDateTime.of(2025, 6, 1, 10, 0), List.of());

        when(findOrderByIdPort.findById(orderId)).thenReturn(Optional.of(order));

        // Act
        Order result = getOrderByIdService.getOrderById(orderIdStr);

        // Assert
        assertNotNull(result);
        assertEquals(orderIdStr, result.getId().toString());
        assertEquals("customer-1", result.getCustomerId());
        assertEquals(OrderStatus.PENDING, result.getStatus());
        verify(findOrderByIdPort).findById(orderId);
    }

    @Test
    void should_throw_OrderNotFoundException_when_order_does_not_exist() {
        // Arrange
        String orderIdStr = "nonexistent-order-id";
        OrderId orderId = OrderId.of(orderIdStr);

        when(findOrderByIdPort.findById(orderId)).thenReturn(Optional.empty());

        // Act & Assert
        OrderNotFoundException exception = assertThrows(
                OrderNotFoundException.class,
                () -> getOrderByIdService.getOrderById(orderIdStr)
        );

        assertTrue(exception.getMessage().contains(orderIdStr));
        verify(findOrderByIdPort).findById(orderId);
    }

    @Test
    void should_delegate_to_findOrderByIdPort_with_correct_OrderId() {
        // Arrange
        String orderIdStr = "abc123";
        OrderId expectedOrderId = OrderId.of(orderIdStr);
        Order order = Order.reconstitute(expectedOrderId, "cust", OrderStatus.PENDING,
                null, LocalDateTime.now(), List.of());

        when(findOrderByIdPort.findById(expectedOrderId)).thenReturn(Optional.of(order));

        // Act
        getOrderByIdService.getOrderById(orderIdStr);

        // Assert
        verify(findOrderByIdPort).findById(argThat(id -> id.toString().equals(orderIdStr)));
    }
}