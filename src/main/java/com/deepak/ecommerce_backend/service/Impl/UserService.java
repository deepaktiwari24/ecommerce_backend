package com.deepak.ecommerce_backend.service.Impl;

import com.deepak.ecommerce_backend.dto.UserDto;
import com.deepak.ecommerce_backend.entity.Cart;
import com.deepak.ecommerce_backend.entity.User;
import com.deepak.ecommerce_backend.exceptions.DuplicateEmailException;
import com.deepak.ecommerce_backend.exceptions.ResourceNotFoundException;
import com.deepak.ecommerce_backend.repository.CartRepository;
import com.deepak.ecommerce_backend.repository.UserRepository;
import com.deepak.ecommerce_backend.service.IUserService;

import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Slf4j
@Service
public class UserService implements IUserService {

    private final UserRepository userRepository;
    private final CartRepository cartRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(CartRepository cartRepository, UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.cartRepository = cartRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public UserDto.Response registerUser(UserDto.RegisterRequest userDto) {
        log.info("User Registration Request with email: {}", userDto.email());
        if (userRepository.existsByEmail(userDto.email())) {
            throw new DuplicateEmailException("User", "email", userDto.email());
        }
        User user = new User();
        user.setName(userDto.name());
        user.setEmail(userDto.email());
        user.setPhone(userDto.phone());
        user.setPassword(passwordEncoder.encode(userDto.password()));
        User savedUser = userRepository.save(user);
        Cart cart = new Cart();
        cart.setUser(user);
        cart.setTotalPrice(BigDecimal.valueOf(0));
        cartRepository.save(cart);
        log.info("Cart with id: {} Created for user with id: {}", cart.getPublicId(), savedUser.getPublicId());
        return new UserDto.Response(
                savedUser.getPublicId(),
                savedUser.getName(),
                savedUser.getEmail(),
                savedUser.getPhone(),
                savedUser.getIsActive(),
                savedUser.getLastLoginAt(),
                savedUser.getCreatedAt(),
                savedUser.getUpdatedAt(),
                savedUser.getRole(),
                cart.getPublicId()
        );
    }

    @Override
    public UserDto.Response getUserByEmail(String email) {
        log.info("Get User by email: {}", email);
        User user = userRepository.findByEmail(email).orElseThrow(() -> new ResourceNotFoundException("User", "email", email));
        return new UserDto.Response(
                user.getPublicId(),
                user.getName(),
                user.getEmail(),
                user.getPhone(),
                user.getIsActive(),
                user.getLastLoginAt(),
                user.getCreatedAt(),
                user.getUpdatedAt(),
                user.getRole(),
                user.getCart().getPublicId()
        );
    }
}
