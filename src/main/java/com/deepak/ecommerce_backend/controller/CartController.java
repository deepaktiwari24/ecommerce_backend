package com.deepak.ecommerce_backend.controller;

import com.deepak.ecommerce_backend.dto.CartDto;
import com.deepak.ecommerce_backend.dto.CartItemDto;
import com.deepak.ecommerce_backend.service.Impl.CartService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("api/v1/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @PostMapping("/items")
    public ResponseEntity<CartDto.CartResponse> addItemToCart(@RequestParam(name = "userPublicId") String userPublicId,@Valid @RequestBody CartItemDto.CartItemRequest cartItemRequest){
        return new ResponseEntity<>(cartService.addItemToCart(userPublicId,cartItemRequest), HttpStatus.OK);
    }

    @DeleteMapping("/items/{productPublicId}")
    public ResponseEntity<CartDto.CartResponse> removeItemFromCart(@PathVariable("productPublicId") String productPublicId, @RequestParam("userPublicId") String userPublicId){
        return new ResponseEntity<>(cartService.removeItemFromCart(userPublicId,productPublicId),HttpStatus.OK);
    }

    @DeleteMapping
    public void clearCart(@RequestParam("userPublicId") String userPublicId){
        cartService.clearCart(userPublicId);
    }

    @GetMapping
    public ResponseEntity<CartItemDto.CartItemResponse> getAllCartItems(){
        return new ResponseEntity<>(cartService.getAllCartItems(),HttpStatus.FOUND);
    }
}
