package org.example.supplementshop.service;

import org.example.supplementshop.model.Order;
import org.example.supplementshop.model.OrderItem;
import org.example.supplementshop.model.Product;
import org.example.supplementshop.model.User;
import org.example.supplementshop.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Serwis do obsługi zamówień.
 * Zawiera logikę biznesową dla operacji na zamówieniach.
 */
@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductService productService;

    public OrderService(OrderRepository orderRepository, ProductService productService) {
        this.orderRepository = orderRepository;
        this.productService = productService;
    }

    /**
     * Tworzy nowe zamówienie.
     */
    @Transactional
    public Order createOrder(User user, Map<Product, Integer> items) {
        Order order = new Order();
        order.setUser(user);
        order.setOrderDate(LocalDateTime.now());
        order.setStatus("PENDING");
        
        BigDecimal total = BigDecimal.ZERO;
        
        for (Map.Entry<Product, Integer> entry : items.entrySet()) {
            Product product = entry.getKey();
            Integer quantity = entry.getValue();
            
            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProduct(product);
            orderItem.setQuantity(quantity);
            orderItem.setPrice(product.getPrice());
            
            order.getItems().add(orderItem);
            total = total.add(product.getPrice().multiply(BigDecimal.valueOf(quantity)));
        }
        
        order.setTotalPrice(total);
        return orderRepository.save(order);
    }

    /**
     * Pobiera zamówienia użytkownika.
     */
    public List<Order> getOrdersByUser(User user) {
        return orderRepository.findByUserOrderByOrderDateDesc(user);
    }

    /**
     * Pobiera wszystkie zamówienia.
     */
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    /**
     * Aktualizuje status zamówienia.
     */
    public Order updateOrderStatus(Long orderId, String status) {
        Optional<Order> orderOpt = orderRepository.findById(orderId);
        if (orderOpt.isPresent()) {
            Order order = orderOpt.get();
            order.setStatus(status);
            return orderRepository.save(order);
        }
        throw new RuntimeException("Zamówienie nie znalezione");
    }
}
