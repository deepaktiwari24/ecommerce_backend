package com.deepak.ecommerce_backend.service.Impl;

import com.deepak.ecommerce_backend.dto.OrderDto;
import com.deepak.ecommerce_backend.entity.*;
import com.deepak.ecommerce_backend.enums.OrderStatus;
import com.deepak.ecommerce_backend.exceptions.InsufficientStockException;
import com.deepak.ecommerce_backend.exceptions.NoItemsInCartException;
import com.deepak.ecommerce_backend.exceptions.OrderNotCancellableException;
import com.deepak.ecommerce_backend.exceptions.ResourceNotFoundException;
import com.deepak.ecommerce_backend.repository.CartRepository;
import com.deepak.ecommerce_backend.repository.OrderRepository;
import com.deepak.ecommerce_backend.repository.UserRepository;
import com.deepak.ecommerce_backend.service.IOrderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class OrderService implements IOrderService {

    private final CartRepository cartRepository;
    private final UserRepository userRepository;
    private final OrderRepository orderRepository;

    public OrderService(CartRepository cartRepository, UserRepository userRepository, OrderRepository orderRepository) {
        this.cartRepository = cartRepository;
        this.userRepository = userRepository;
        this.orderRepository = orderRepository;
    }

    @Override
    public OrderDto.OrderResponse checkout(String userPublicId) {
        Order order = new Order();
        log.info("Order Engine : Initialling full cart transaction checkout for order with id: {}, user with id: {}", order.getPublicId(), userPublicId);
        User user = userRepository.findByPublicId(userPublicId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userPublicId));
        Cart cart = cartRepository.findByPublicId(userPublicId)
                .orElseThrow(() -> new ResourceNotFoundException("User Cart", "user id", userPublicId));
        List<CartItem> cartItems = cart.getCartItem().stream().toList();
        if (cartItems.isEmpty()) {
            throw new NoItemsInCartException();
        }
        BigDecimal totalAmount = getBigDecimal(cartItems);
        order.setUser(user);
        order.setStatus(OrderStatus.PENDING);
        order.setTotalAmount(totalAmount);
        order.setShippingAddress("Shipping Address");
        List<OrderItem> orderItems = cartItems.stream()
                .map(cartItem -> OrderItem.builder()
                        .order(order)
                        .product(cartItem.getProduct())
                        .quantity(cartItem.getQuantity())
                        .price(cartItem.getProduct().getPrice())
                        .build()).collect(Collectors.toCollection(ArrayList::new));
        order.setOrderItem(orderItems);
        Order saved = orderRepository.save(order);
        log.info("Order Engine : Checkout Transaction successfully committed for order with id: {}, user with id: {}", order.getPublicId(), userPublicId);
        cart.getCartItem().clear();
        return new OrderDto.OrderResponse(
                saved.getStatus(),
                saved.getShippingAddress(),
                saved.getTotalAmount(),
                saved.getPublicId()
        );
    }

    private static BigDecimal getBigDecimal(List<CartItem> cartItems) {
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (CartItem cartItem : cartItems) {
            Product product = cartItem.getProduct();
            int currentQuantity = product.getStockQuantity();
            int requestedQuantity = cartItem.getQuantity();
            if (currentQuantity < requestedQuantity) {
                throw new InsufficientStockException(product.getName(),requestedQuantity,currentQuantity);
            } else {
                product.setStockQuantity(currentQuantity - requestedQuantity);
            }
             totalAmount = totalAmount.add(product.getPrice().multiply(BigDecimal.valueOf(requestedQuantity)));
        }
        return totalAmount;
    }

    @Override
    public OrderDto.OrderResponse cancel(String publicId) {
        log.info("Order Engine: Cancellation for order with id: {} is Initiated", publicId);
        Order order = orderRepository.findByPublicId(publicId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", publicId));
        if (OrderStatus.CANCELLED.equals(order.getStatus()) || OrderStatus.SHIPPED.equals(order.getStatus())) {
            throw new OrderNotCancellableException(order.getPublicId(), order.getStatus());
        }
        List<OrderItem> orderItems = order.getOrderItem().stream().toList();
        for (OrderItem orderItem : orderItems) {
            int orderedQuantity = orderItem.getQuantity();
            int currentStock = orderItem.getProduct().getStockQuantity();
            orderItem.getProduct().setStockQuantity(currentStock + orderedQuantity);
        }
        order.setStatus(OrderStatus.CANCELLED);
        Order saved = orderRepository.save(order);
        log.info("Order Engine : order with id: {} has been marked as CANCELLED. Inventory stock restored pr.", publicId);
        return new OrderDto.OrderResponse(
                saved.getStatus(),
                saved.getShippingAddress(),
                saved.getTotalAmount(),
                saved.getPublicId()
        );
    }
}
