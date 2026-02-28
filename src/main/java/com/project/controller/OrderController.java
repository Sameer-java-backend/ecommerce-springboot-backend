package com.project.controller;

import com.project.dto.OrderResponse;
import com.project.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    // Place Order API
    @PostMapping("/place/{userId}")
    public ResponseEntity<OrderResponse> placeOrder(@PathVariable Long userId) {
        OrderResponse response = orderService.placeOrder(userId);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }
}