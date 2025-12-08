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
 * Serwis do obslugi zamowien.
 */
@Service
public class OrderService {

    private final OrderRepository orderRepository;

    public OrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    /**
     * Tworzy nowe zamowienie z danymi dostawy.
     */
    @Transactional
    public Order createOrder(User user, Map<Product, Integer> items,
                            String firstName, String lastName,
                            String street, String city, String postalCode,
                            String phone, String notes, String paymentMethod) {
        
        Order order = new Order();
        order.setUser(user);
        order.setOrderDate(LocalDateTime.now());
        order.setStatus("NOWE");
        
        // Dane dostawy
        order.setDeliveryFirstName(firstName);
        order.setDeliveryLastName(lastName);
        order.setDeliveryStreet(street);
        order.setDeliveryCity(city);
        order.setDeliveryPostalCode(postalCode);
        order.setDeliveryPhone(phone);
        order.setNotes(notes);
        order.setPaymentMethod(paymentMethod);
        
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
     * Pobiera zamowienia uzytkownika.
     */
    public List<Order> getOrdersByUser(User user) {
        return orderRepository.findByUserOrderByOrderDateDesc(user);
    }

    /**
     * Pobiera zamowienie po ID z produktami.
     */
    public Optional<Order> getOrderById(Long id) {
        return orderRepository.findByIdWithItems(id);
    }

    /**
     * Pobiera wszystkie zamowienia.
     */
    public List<Order> getAllOrders() {
        return orderRepository.findAllByOrderByOrderDateDesc();
    }

    /**
     * Aktualizuje status zamowienia.
     */
    @Transactional
    public Order updateOrderStatus(Long orderId, String status) {
        Optional<Order> orderOpt = orderRepository.findById(orderId);
        if (orderOpt.isPresent()) {
            Order order = orderOpt.get();
            order.setStatus(status);
            return orderRepository.save(order);
        }
        throw new RuntimeException("Zamowienie nie znalezione");
    }
    
    /**
     * Mapuje status na czytelna nazwe.
     */
    public static String getStatusDisplayName(String status) {
        return switch (status) {
            case "NOWE" -> "Nowe";
            case "W_REALIZACJI" -> "W realizacji";
            case "WYSLANE" -> "Wyslane";
            case "DOSTARCZONE" -> "Dostarczone";
            case "ANULOWANE" -> "Anulowane";
            default -> status;
        };
    }
}
