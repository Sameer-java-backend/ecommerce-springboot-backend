package com.project.entities;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "cart_items")
@Data
public class CartItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Har Item kisi na kisi Cart ka hissa hoga
    @ManyToOne
    @JoinColumn(name = "cart_id") // Foreign Key column
    private Cart cart;

    // Har Item kisi na kisi Product se juda hoga
    @ManyToOne
    @JoinColumn(name = "product_id")
    private Product product;

    private Integer quantity; // Kitne pieces khareedne hain
}