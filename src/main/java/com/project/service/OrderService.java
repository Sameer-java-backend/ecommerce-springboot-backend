package com.project.service;

import com.project.dto.OrderItemDto;
import com.project.dto.OrderResponse;
import com.project.entities.*;
import com.project.repository.CartRepository;
import com.project.repository.OrderRepository;
import com.project.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class OrderService {

    @Autowired private CartRepository cartRepository;
    @Autowired private OrderRepository orderRepository;
    @Autowired private ProductRepository productRepository;

    @Transactional // Bahut Zaroori: Agar stock deduction mein error aaye, toh aadha order save na ho
    public OrderResponse placeOrder(Long userId) {
        
        // 1. User ka Cart nikalo
        Cart cart = cartRepository.findByUserId(userId);
        if (cart == null || cart.getItems().isEmpty()) {
            throw new RuntimeException("Cart is empty! Cannot place order.");
        }

        // 2. Naya Order (Bill) banao
        Order order = new Order();
        order.setUser(cart.getUser());
        order.setOrderStatus("CONFIRMED");
        BigDecimal totalAmount = BigDecimal.ZERO;

        // 3. Cart ke har ek item ko Order Item mein convert karo
        for (CartItem cartItem : cart.getItems()) {
            Product product = cartItem.getProduct();

            // Stock Check karo (Kahin aakhiri bacha hua item kisi aur ne toh nahi khareed liya?)
            if (product.getStockQuantity() < cartItem.getQuantity()) {
                throw new RuntimeException("Product '" + product.getName() + "' is out of stock!");
            }

            // Naya OrderItem banao
            OrderItem orderItem = new OrderItem();
            orderItem.setProduct(product);
            orderItem.setOrder(order);
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setPrice(product.getPrice()); // Future proofing: Aaj ka price lock kar diya

            // Order ki list mein add karo
            order.getOrderItems().add(orderItem);
            
            // Total amount calculate karo
            totalAmount = totalAmount.add(orderItem.getPrice().multiply(new BigDecimal(orderItem.getQuantity())));

            // 4. Sabse Important: Product ka stock kam karo
            product.setStockQuantity(product.getStockQuantity() - cartItem.getQuantity());
            productRepository.save(product);
        }

        order.setTotalAmount(totalAmount);

        // 5. Order ko database mein save karo
        Order savedOrder = orderRepository.save(order);

        // 6. User ka Cart khali (Empty) kar do
        cart.getItems().clear();
        cart.setTotalPrice(BigDecimal.ZERO);
        cartRepository.save(cart);

        // 7. Wapas Response bhejo
        return mapToOrderResponse(savedOrder);
    }

    //  Entity se DTO banane ke liye
    private OrderResponse mapToOrderResponse(Order order) {
        List<OrderItemDto> itemDtos = order.getOrderItems().stream()
                .map(item -> new OrderItemDto(
                        item.getProduct().getId(),
                        item.getProduct().getName(),
                        item.getQuantity(),
                        item.getPrice()
                )).collect(Collectors.toList());

        return new OrderResponse(
                order.getId(),
                order.getOrderDate(),
                order.getOrderStatus(),
                order.getTotalAmount(),
                itemDtos
        );
    }
}