package com.mfpe.port.out;

import com.mfpe.model.enums.OrderStatus;

/*
 * Puerto de salida para notificaciones de cambio de estado de órdenes.
 * Aplicación y dominio usan este puerto sin conocer la implementación.
 */
public interface NotificationService {
    void notifyOrderStatusChange(String orderId, OrderStatus status);
}