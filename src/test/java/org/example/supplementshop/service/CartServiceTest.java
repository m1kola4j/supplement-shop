package org.example.supplementshop.service;

import org.example.supplementshop.model.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testy jednostkowe dla koszyka zakupowego.
 * Koszyk nie ma żadnych zależności więc testujemy go bezpośrednio.
 */
class CartServiceTest {

    private CartService cartService;
    private Product product1;
    private Product product2;

    @BeforeEach
    void setUp() {
        // Nowy pusty koszyk przed każdym testem
        cartService = new CartService();
        product1 = new Product(1L, "Witamina C", "Opis", new BigDecimal("29.99"), "Witaminy", 100);
        product2 = new Product(2L, "Omega-3", "Opis", new BigDecimal("49.99"), "Suplementy", 50);
    }

    @Test
    @DisplayName("Dodawanie produktu do pustego koszyka")
    void addToCart_addsProductWithQuantityOne() {
        cartService.addToCart(product1);

        Map<Product, Integer> items = cartService.getCartItems();
        
        // W koszyku powinien być 1 produkt z ilością 1
        assertEquals(1, items.size());
        assertEquals(1, items.get(product1));
    }

    @Test
    @DisplayName("Dodanie tego samego produktu dwa razy zwiększa ilość")
    void addToCart_sameProductTwice_increasesQuantity() {
        cartService.addToCart(product1);
        cartService.addToCart(product1);

        Map<Product, Integer> items = cartService.getCartItems();
        
        // Nadal 1 pozycja ale ilość = 2
        assertEquals(1, items.size());
        assertEquals(2, items.get(product1));
    }

    @Test
    @DisplayName("Usuwanie produktu z koszyka")
    void removeFromCart_removesProduct() {
        // Dodajemy dwa różne produkty
        cartService.addToCart(product1);
        cartService.addToCart(product2);

        // Usuwamy pierwszy
        cartService.removeFromCart(product1);

        Map<Product, Integer> items = cartService.getCartItems();
        
        // Zostaje tylko drugi produkt
        assertEquals(1, items.size());
        assertNull(items.get(product1));
        assertEquals(1, items.get(product2));
    }

    @Test
    @DisplayName("Obliczanie sumy koszyka - kilka produktów")
    void getTotalPrice_calculatesCorrectSum() {
        // 2x Witamina C (29.99) + 1x Omega-3 (49.99)
        cartService.addToCart(product1);
        cartService.addToCart(product1);
        cartService.addToCart(product2);

        BigDecimal total = cartService.getTotalPrice();

        // 29.99 * 2 + 49.99 = 109.97
        assertEquals(new BigDecimal("109.97"), total);
    }

    @Test
    @DisplayName("Liczenie wszystkich sztuk w koszyku")
    void getTotalItemsCount_countsAllItems() {
        // 2 sztuki produktu 1 + 1 sztuka produktu 2
        cartService.addToCart(product1);
        cartService.addToCart(product1);
        cartService.addToCart(product2);

        int count = cartService.getTotalItemsCount();

        // Razem 3 sztuki
        assertEquals(3, count);
    }

    @Test
    @DisplayName("Czyszczenie koszyka usuwa wszystko")
    void clearCart_removesAllItems() {
        cartService.addToCart(product1);
        cartService.addToCart(product2);

        cartService.clearCart();

        // Koszyk powinien być pusty
        assertTrue(cartService.isEmpty());
        assertEquals(0, cartService.getTotalItemsCount());
    }

    @Test
    @DisplayName("Zmniejszanie ilości produktu o 1")
    void decreaseQuantity_reducesQuantityByOne() {
        // Dodajemy 2 sztuki
        cartService.addToCart(product1);
        cartService.addToCart(product1);

        // Zmniejszamy o 1
        cartService.decreaseQuantity(product1);

        // Powinna zostać 1 sztuka
        assertEquals(1, cartService.getCartItems().get(product1));
    }

    @Test
    @DisplayName("Zmniejszenie ilości do 0 usuwa produkt z koszyka")
    void decreaseQuantity_toZero_removesProduct() {
        // Tylko 1 sztuka
        cartService.addToCart(product1);

        // Zmniejszamy - powinno usunąć
        cartService.decreaseQuantity(product1);

        // Produkt zniknął z koszyka
        assertNull(cartService.getCartItems().get(product1));
        assertTrue(cartService.isEmpty());
    }
}
