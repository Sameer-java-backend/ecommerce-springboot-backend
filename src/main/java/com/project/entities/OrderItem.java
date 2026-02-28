package com.project.entities;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;

@Entity
@Table(name = "order_items")
@Data
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Har OrderItem kisi Order ka hissa hoga
    @ManyToOne
    @JoinColumn(name = "order_id")
    private Order order;

    // Kaunsa product khareeda gaya
    @ManyToOne
    @JoinColumn(name = "product_id")
    private Product product;

    private Integer quantity;

 
    private BigDecimal price; 
}