package org.example.supplementshop.repository;

import org.example.supplementshop.model.Order;
import org.example.supplementshop.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repozytorium do operacji na zamowieniach.
 */
@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    
    List<Order> findByUser(User user);
    
    List<Order> findByStatus(String status);
    
    List<Order> findByUserOrderByOrderDateDesc(User user);
}

