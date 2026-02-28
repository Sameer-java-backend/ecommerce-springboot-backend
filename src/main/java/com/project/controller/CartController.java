package com.project.controller;

import com.project.dto.CartItemRequest;
import com.project.dto.CartResponse;
import com.project.service.CartService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    @Autowired
    private CartService cartService;

    // Cart mein item add karne ki API
    @PostMapping("/add/{userId}")
    public ResponseEntity<CartResponse> addItemToCart(
            @PathVariable Long userId, 
            @Valid @RequestBody CartItemRequest request) {
            
        CartResponse response = cartService.addItemToCart(userId, request);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }
    
    
 // View Cart API
    @GetMapping("/{userId}")
    public ResponseEntity<CartResponse> getCartByUserId(@PathVariable Long userId) {
        CartResponse response = cartService.getCartByUserId(userId);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    // Remove Item from Cart API
    @DeleteMapping("/remove/{userId}/{productId}")
    public ResponseEntity<CartResponse> removeItemFromCart(
            @PathVariable Long userId, 
            @PathVariable Long productId) {
            
        CartResponse response = cartService.removeItemFromCart(userId, productId);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}