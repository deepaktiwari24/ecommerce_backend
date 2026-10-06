package com.deepak.ecommerce_backend.dto;

import com.deepak.ecommerce_backend.enums.OrderStatus;

import java.math.BigDecimal;

public class OrderDto {
    public record OrderResponse(
            OrderStatus status,
            String shippingAddress,
            BigDecimal totalAmount,
            String orderPublicId
    ){}
}
