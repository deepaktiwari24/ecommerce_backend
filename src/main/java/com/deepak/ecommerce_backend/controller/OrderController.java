package com.deepak.ecommerce_backend.controller;

import com.deepak.ecommerce_backend.dto.OrderDto;
import com.deepak.ecommerce_backend.entity.Order;
import com.deepak.ecommerce_backend.service.Impl.OrderService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("api/v1/order")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("/checkout")
    public ResponseEntity<OrderDto.OrderResponse> checkout(@RequestParam("userPublicId") String userPublicId){
        return new ResponseEntity<>(orderService.checkout(userPublicId), HttpStatus.OK);
    }

    @DeleteMapping("/cancel/{orderPublicId}")
    public ResponseEntity<OrderDto.OrderResponse> cancel(@PathVariable("orderPublicId") String orderPublicId){
        return new ResponseEntity<>(orderService.cancel(orderPublicId), HttpStatus.ACCEPTED);
    }
}
