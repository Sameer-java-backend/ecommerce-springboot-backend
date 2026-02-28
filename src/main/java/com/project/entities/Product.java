package com.project.entities;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;

@Entity
@Table(name = "products")
@Data
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(length = 1000) 
    private String description;

    @Column(nullable = false)
    private BigDecimal price; 
    @Column(nullable = false)
    private Integer stockQuantity; 
    
    @org.hibernate.annotations.CreationTimestamp
    @Column(updatable = false) 
    private java.time.LocalDateTime createdAt;

    @org.hibernate.annotations.UpdateTimestamp
    private java.time.LocalDateTime updatedAt;
}