package com.deepak.ecommerce_backend.service.Impl;

import com.deepak.ecommerce_backend.dto.CartDto;
import com.deepak.ecommerce_backend.dto.CartItemDto;
import com.deepak.ecommerce_backend.entity.Cart;
import com.deepak.ecommerce_backend.entity.CartItem;
import com.deepak.ecommerce_backend.entity.Product;
import com.deepak.ecommerce_backend.repository.CartItemRepository;
import com.deepak.ecommerce_backend.repository.CartRepository;
import com.deepak.ecommerce_backend.repository.ProductRepository;
import com.deepak.ecommerce_backend.service.ICartService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
public class CartService implements ICartService {

    private final CartRepository cartRepository;
    private final ProductRepository productRepository;
    private final CartItemRepository cartItemRepository;

    public CartService(CartRepository cartRepository, ProductRepository productRepository, CartItemRepository cartItemRepository) {
        this.cartRepository = cartRepository;
        this.productRepository = productRepository;
        this.cartItemRepository = cartItemRepository;
    }

    @Override
    @Transactional
    public CartDto.CartResponse addItemToCart(String userPublicId, CartItemDto.CartItemRequest cartItemRequest) {
        log.info("Adding item to cart for user with id: {}", userPublicId);
        Cart cart = cartRepository.findByPublicId(userPublicId)
                .orElseThrow(() -> new RuntimeException("No User found"));
        Product product = productRepository.findByPublicId(cartItemRequest.productPublicId())
                .orElseThrow(() -> new RuntimeException("Product not found"));
        Optional<CartItem> existingCartItem = cart.getCartItem()
                .stream().filter(cartItem -> cartItem.getProduct().equals(product)).findFirst();
        if (existingCartItem.isPresent()) {
            int updatedQuantity = existingCartItem.get().getQuantity() + cartItemRequest.quantity();
            existingCartItem.get().setQuantity(updatedQuantity);
        } else {
            cart.getCartItem().add(CartItem.builder()
                    .cart(cart)
                    .quantity(cartItemRequest.quantity())
                    .product(product)
                    .build());
        }
        BigDecimal aggregatedTotal = calculatePrice(cart);
        cart.setTotalPrice(aggregatedTotal);
        Cart savedCart = cartRepository.save(cart);
        log.info("Added a new item to cart for user with id: {}", userPublicId);
        return new CartDto.CartResponse(
                savedCart.getPublicId(),
                savedCart.getTotalPrice()
        );
    }

    @Override
    public CartItemDto.CartItemResponse getAllCartItems() {
        log.info("Getting all cart items");
        List<CartItem> cartItemList = cartItemRepository.findAll();
        List<CartItemDto.Items> itemResponses = cartItemList.stream().map(items -> new CartItemDto.Items(
                items.getPublicId(),
                items.getQuantity(),
                items.getCreatedAt(),
                items.getUpdatedAt()
        )).toList();
        log.info("Returning {}", cartItemList.size());
        return new CartItemDto.CartItemResponse(
                itemResponses
        );
    }

    @Override
    @Transactional
    public CartDto.CartResponse removeItemFromCart(String userPublicId, String productPublicId) {
        log.info("Deleting item from cart for user with id: {}", userPublicId);
        Cart cart = cartRepository.findByPublicId(userPublicId)
                .orElseThrow(() -> new RuntimeException("No active cart"));
        CartItem cartItemToRemove = cart.getCartItem().stream()
                .filter(cartItem -> cartItem.getProduct().getPublicId().equals(productPublicId)).findFirst().orElseThrow(() -> new RuntimeException("no active product in cartItems"));
        cart.getCartItem().remove(cartItemToRemove);
        BigDecimal recalculatedPrice = calculatePrice(cart);
        cart.setTotalPrice(recalculatedPrice);
        Cart savedCart = cartRepository.save(cart);
        log.info("Removed a item from cart for user with id {}", userPublicId);
        return new CartDto.CartResponse(
                savedCart.getPublicId(),
                savedCart.getTotalPrice()
        );
    }

    @Override
    @Transactional
    public void clearCart(String  userPublicId) {
        log.info("Clearing cart for user with id: {}", userPublicId);
        Cart cart = cartRepository.findByPublicId(userPublicId).orElseThrow(() -> new RuntimeException("No Active cart"));
        cart.getCartItem().clear();
        cart.setTotalPrice(BigDecimal.ZERO);
        cartRepository.save(cart);
        log.info("Removed a cart for user with id: {}", userPublicId);
    }

    private static BigDecimal calculatePrice(Cart cart) {
        return cart.getCartItem().stream()
                .map(cartItem -> cartItem.getProduct().getPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

}
