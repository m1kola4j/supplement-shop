package org.example.supplementshop.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Encja zamowienia.
 */
@Entity
@Table(name = "orders")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private LocalDateTime orderDate;

    @Column(nullable = false)
    private String status;

    @Column(nullable = false)
    private BigDecimal totalPrice;

    @Column(nullable = false)
    private String deliveryFirstName;
    
    @Column(nullable = false)
    private String deliveryLastName;
    
    @Column(nullable = false)
    private String deliveryStreet;
    
    @Column(nullable = false)
    private String deliveryCity;
    
    @Column(nullable = false)
    private String deliveryPostalCode;
    
    @Column(nullable = false)
    private String deliveryPhone;
    
    @Column
    private String notes;
    
    @Column(nullable = false)
    private String paymentMethod;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<OrderItem> items = new ArrayList<>();
}
