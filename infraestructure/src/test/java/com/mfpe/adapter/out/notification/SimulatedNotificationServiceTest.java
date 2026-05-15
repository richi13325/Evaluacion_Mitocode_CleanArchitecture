package com.mfpe.adapter.out.notification;

import com.mfpe.model.enums.OrderStatus;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

class SimulatedNotificationServiceTest {

    @Test
    void notifyOrderStatusChange_should_not_throw_exception() {
        // Arrange
        SimulatedNotificationService service = new SimulatedNotificationService();
        String orderId = "order-123";
        OrderStatus status = OrderStatus.PAID;

        // Act & Assert
        assertDoesNotThrow(() -> service.notifyOrderStatusChange(orderId, status));
    }

    @Test
    void notifyOrderStatusChange_should_not_throw_for_any_status() {
        // Arrange
        SimulatedNotificationService service = new SimulatedNotificationService();
        String orderId = "order-456";

        // Act & Assert - all statuses
        assertDoesNotThrow(() -> service.notifyOrderStatusChange(orderId, OrderStatus.PENDING));
        assertDoesNotThrow(() -> service.notifyOrderStatusChange(orderId, OrderStatus.PAID));
        assertDoesNotThrow(() -> service.notifyOrderStatusChange(orderId, OrderStatus.CANCELLED));
    }

    @Test
    void notifyOrderStatusChange_should_not_throw_for_any_order_id() {
        // Arrange
        SimulatedNotificationService service = new SimulatedNotificationService();

        // Act & Assert
        assertDoesNotThrow(() -> service.notifyOrderStatusChange(null, OrderStatus.PAID));
        assertDoesNotThrow(() -> service.notifyOrderStatusChange("", OrderStatus.PAID));
        assertDoesNotThrow(() -> service.notifyOrderStatusChange("any-order-id", OrderStatus.PENDING));
    }
}