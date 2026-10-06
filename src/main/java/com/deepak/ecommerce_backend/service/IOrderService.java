package com.deepak.ecommerce_backend.service;

import com.deepak.ecommerce_backend.dto.CartDto;
import com.deepak.ecommerce_backend.dto.CartItemDto;
import com.deepak.ecommerce_backend.dto.OrderDto;

import java.util.UUID;

public interface IOrderService {
   OrderDto.OrderResponse checkout(String userPublicId);
   OrderDto.OrderResponse cancel(String publicId);

}
