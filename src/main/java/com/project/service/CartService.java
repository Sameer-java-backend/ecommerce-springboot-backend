package com.project.service;

import com.project.dto.CartItemDto;
import com.project.dto.CartItemRequest;
import com.project.dto.CartResponse;
import com.project.entities.Cart;
import com.project.entities.CartItem;
import com.project.entities.Product;
import com.project.entities.User;
import com.project.exception.ResourceNotFoundException;
import com.project.repository.CartRepository;
import com.project.repository.ProductRepository;
import com.project.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class CartService {

    @Autowired private CartRepository cartRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private ProductRepository productRepository;

    // 1. Add Item to Cart
    @Transactional 
    public CartResponse addItemToCart(Long userId, CartItemRequest request) {
        
        // Step 1 & 2:Find user and Product 
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));

        // Step 3: Stock Check karo
        if (product.getStockQuantity() < request.getQuantity()) {
            throw new RuntimeException("Sorry! Only " + product.getStockQuantity() + " items left in stock.");
        }

        // Step 4: User ka Cart nikalo, agar nahi hai toh naya banao
        Cart cart = cartRepository.findByUserId(userId);
        if (cart == null) {
            cart = new Cart();
            cart.setUser(user);
        }

        // Step 5: Check karo kya ye product pehle se cart mein hai?
        Optional<CartItem> existingItem = cart.getItems().stream()
                .filter(item -> item.getProduct().getId().equals(product.getId()))
                .findFirst();

        if (existingItem.isPresent()) {
            // Agar pehle se hai, toh sirf quantity badhao
            CartItem item = existingItem.get();
            int newQuantity = item.getQuantity() + request.getQuantity();
            
            // Wapas stock check karo nayi quantity ke sath
            if (product.getStockQuantity() < newQuantity) {
                throw new RuntimeException("Not enough stock for this quantity!");
            }
            item.setQuantity(newQuantity);
        } else {
            // Agar nahi hai, toh naya item banakar cart mein daalo
            CartItem newItem = new CartItem();
            newItem.setProduct(product);
            newItem.setCart(cart);
            newItem.setQuantity(request.getQuantity());
            cart.getItems().add(newItem);
        }

        // Step 6: Total Price update karo aur Save karo
        updateCartTotal(cart);
        Cart savedCart = cartRepository.save(cart);

        return mapToCartResponse(savedCart);
    }
    
 // 2. View Cart 
    public CartResponse getCartByUserId(Long userId) {
        Cart cart = cartRepository.findByUserId(userId);
        if (cart == null) {
            throw new ResourceNotFoundException("Cart is empty or doesn't exist for user ID: " + userId);
        }
        return mapToCartResponse(cart);
    }
    
 // 3. Remove Item from Cart
    @Transactional
    public CartResponse removeItemFromCart(Long userId, Long productId) {
        // Step 1: User ka cart nikalo
        Cart cart = cartRepository.findByUserId(userId);
        if (cart == null) {
            throw new ResourceNotFoundException("Cart not found for user ID: " + userId);
        }

        // Step 2: Dhoondo ki kya wo product sach mein cart mein hai?
        CartItem itemToRemove = cart.getItems().stream()
                .filter(item -> item.getProduct().getId().equals(productId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Product not found in the cart"));

        // Step 3: Cart ki list se us item ko hata do
        cart.getItems().remove(itemToRemove);

        // Step 4: Total Price update karo aur save karo
        updateCartTotal(cart);
        Cart savedCart = cartRepository.save(cart);

        return mapToCartResponse(savedCart);
    }


    // Total Price calculate karne ka logic
    private void updateCartTotal(Cart cart) {
        BigDecimal total = BigDecimal.ZERO;
        for (CartItem item : cart.getItems()) {
            // Price * Quantity 
            BigDecimal itemTotal = item.getProduct().getPrice().multiply(new BigDecimal(item.getQuantity()));
            total = total.add(itemTotal);
        }
        cart.setTotalPrice(total);
    }

    // Entity se DTO banane ka logic
    private CartResponse mapToCartResponse(Cart cart) {
        List<CartItemDto> itemDtos = cart.getItems().stream()
                .map(item -> new CartItemDto(
                        item.getProduct().getId(),
                        item.getProduct().getName(),
                        item.getQuantity(),
                        item.getProduct().getPrice(),
                        item.getProduct().getPrice().multiply(new BigDecimal(item.getQuantity())) // Item total
                )).collect(Collectors.toList());

        return new CartResponse(cart.getId(), cart.getUser().getId(), itemDtos, cart.getTotalPrice());
    }
}