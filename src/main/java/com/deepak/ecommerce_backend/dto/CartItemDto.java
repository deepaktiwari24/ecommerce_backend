package com.deepak.ecommerce_backend.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public class CartItemDto {
    public record CartItemRequest(

            @NotNull( message = "Product Public Id is required")
            String productPublicId,

            @Min(value = 1, message = "Quantity must be at least 1")
            Integer quantity,

            @NotNull(message = "Cart Public Id is required")
            String cartPublicId
    ){}

    public record Items(
            String cartItemPublicId,
            Integer quantity,
            Instant createdAt,
            Instant updatedAt
    ){}

    public record CartItemResponse(
           List<Items> cartItems
    ){}

}
