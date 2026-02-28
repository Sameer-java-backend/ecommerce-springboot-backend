package com.project.entities;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders")
@Data
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Kis user ne order kiya
    @ManyToOne // Ek user multiple orders kar sakta hai (Past orders history)
    @JoinColumn(name = "user_id")
    private User user;

    // Order mein kya-kya saamaan hai
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL)
    private List<OrderItem> orderItems = new ArrayList<>();

    private BigDecimal totalAmount;
    
    private String orderStatus; // PENDING, DELIVERED, CANCELLED

    @org.hibernate.annotations.CreationTimestamp
    private LocalDateTime orderDate;
}