package org.example.supplementshop.service;

import com.vaadin.flow.spring.annotation.VaadinSessionScope;
import org.example.supplementshop.model.Product;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/**
 * Serwis koszyka zakupowego.
 * Przechowuje produkty w sesji przegladarki (dziala dla wszystkich).
 */
@Service
@VaadinSessionScope
public class CartService {

    private final Map<Product, Integer> cartItems = new HashMap<>();

    public void addToCart(Product product) {
        cartItems.merge(product, 1, Integer::sum);
    }

    public void removeFromCart(Product product) {
        cartItems.remove(product);
    }

    public void updateQuantity(Product product, int quantity) {
        if (quantity <= 0) {
            cartItems.remove(product);
        } else {
            cartItems.put(product, quantity);
        }
    }

    public void increaseQuantity(Product product) {
        cartItems.merge(product, 1, Integer::sum);
    }

    public void decreaseQuantity(Product product) {
        Integer currentQty = cartItems.get(product);
        if (currentQty != null) {
            if (currentQty <= 1) {
                cartItems.remove(product);
            } else {
                cartItems.put(product, currentQty - 1);
            }
        }
    }

    public Map<Product, Integer> getCartItems() {
        return new HashMap<>(cartItems);
    }

    public int getTotalItemsCount() {
        return cartItems.values().stream().mapToInt(Integer::intValue).sum();
    }

    public BigDecimal getTotalPrice() {
        return cartItems.entrySet().stream()
                .map(entry -> entry.getKey().getPrice().multiply(BigDecimal.valueOf(entry.getValue())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public void clearCart() {
        cartItems.clear();
    }

    public boolean isEmpty() {
        return cartItems.isEmpty();
    }
}
