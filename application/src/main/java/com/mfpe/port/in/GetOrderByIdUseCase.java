package com.mfpe.port.in;

import com.mfpe.model.entity.Order;

/*
 * Puerto de entrada para consultar una orden por su ID.
 */
public interface GetOrderByIdUseCase {
    Order getOrderById(String orderId);
}
