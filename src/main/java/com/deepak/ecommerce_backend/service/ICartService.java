package com.deepak.ecommerce_backend.service;

import com.deepak.ecommerce_backend.dto.CartDto;
import com.deepak.ecommerce_backend.dto.CartItemDto;

import java.util.UUID;

public interface ICartService {
    CartDto.CartResponse addItemToCart(String userPublicId, CartItemDto.CartItemRequest cartItemRequest);
    CartItemDto.CartItemResponse getAllCartItems();
    CartDto.CartResponse removeItemFromCart(String userPublicId,String productPublicId);
    void clearCart(String userPublicId);
}
