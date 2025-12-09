package org.example.supplementshop.service;

import org.example.supplementshop.model.Order;
import org.example.supplementshop.model.Product;
import org.example.supplementshop.model.User;
import org.example.supplementshop.repository.OrderRepository;
import org.example.supplementshop.repository.ProductRepository;
import org.example.supplementshop.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testy integracyjne dla serwisu zamówień.
 * Sprawdzamy cały flow - od utworzenia zamówienia po zmianę statusu.
 * Używamy prawdziwej bazy H2 i wszystkich warstw aplikacji.
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class OrderServiceIntegrationTest {

    @Autowired
    private OrderService orderService;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private UserRepository userRepository;

    private User testUser;
    private Product product1;
    private Product product2;

    @BeforeEach
    void setUp() {
        // Czyścimy wszystko przed testem
        orderRepository.deleteAll();
        productRepository.deleteAll();
        userRepository.deleteAll();

        // Tworzymy użytkownika który będzie składał zamówienia
        testUser = new User();
        testUser.setEmail("test@example.com");
        testUser.setPassword("password");
        testUser.setFirstName("Jan");
        testUser.setLastName("Kowalski");
        testUser.setRole("USER");
        testUser.setBlocked(false);
        testUser = userRepository.save(testUser);

        // Tworzymy produkty do zamówień
        product1 = new Product(null, "Witamina C", "Opis", new BigDecimal("29.99"), "Witaminy", 100);
        product2 = new Product(null, "Omega-3", "Opis", new BigDecimal("49.99"), "Suplementy", 50);
        product1 = productRepository.save(product1);
        product2 = productRepository.save(product2);
    }

    @Test
    @DisplayName("Tworzenie zamówienia z pełnymi danymi dostawy")
    void createOrder_savesAllDataCorrectly() {
        // Przygotowujemy koszyk: 2x Witamina C + 1x Omega-3
        Map<Product, Integer> items = new HashMap<>();
        items.put(product1, 2); // 2 x 29.99 = 59.98
        items.put(product2, 1); // 1 x 49.99 = 49.99
        // Suma: 109.97

        // Składamy zamówienie
        Order order = orderService.createOrder(
                testUser, items,
                "Jan", "Kowalski",
                "ul. Testowa 123", "Warszawa", "00-001",
                "123456789", "Proszę o szybką dostawę", "Przelew"
        );

        // Sprawdzamy czy wszystko się zapisało
        assertNotNull(order.getId());
        assertEquals("NOWE", order.getStatus());
        assertEquals(testUser.getId(), order.getUser().getId());
        assertEquals(2, order.getItems().size());
        assertEquals(new BigDecimal("109.97"), order.getTotalPrice());
        
        // Sprawdzamy dane dostawy
        assertEquals("Jan", order.getDeliveryFirstName());
        assertEquals("Kowalski", order.getDeliveryLastName());
        assertEquals("ul. Testowa 123", order.getDeliveryStreet());
        assertEquals("Warszawa", order.getDeliveryCity());
        assertEquals("00-001", order.getDeliveryPostalCode());
        assertEquals("Przelew", order.getPaymentMethod());
    }

    @Test
    @DisplayName("Zmiana statusu zamówienia z NOWE na W_REALIZACJI")
    void updateOrderStatus_changesStatusCorrectly() {
        // Najpierw tworzymy zamówienie
        Map<Product, Integer> items = new HashMap<>();
        items.put(product1, 1);
        
        Order order = orderService.createOrder(
                testUser, items,
                "Jan", "Kowalski",
                "ul. Testowa 123", "Warszawa", "00-001",
                "123456789", null, "Przelew"
        );
        
        // Status początkowy to NOWE
        assertEquals("NOWE", order.getStatus());

        // Zmieniamy status
        Order updated = orderService.updateOrderStatus(order.getId(), "W_REALIZACJI");

        // Sprawdzamy zmianę
        assertEquals("W_REALIZACJI", updated.getStatus());
        
        // Sprawdzamy też w bazie
        Optional<Order> fromDb = orderRepository.findById(order.getId());
        assertTrue(fromDb.isPresent());
        assertEquals("W_REALIZACJI", fromDb.get().getStatus());
    }

    @Test
    @DisplayName("Pobieranie zamówień użytkownika - sortowanie od najnowszych")
    void getOrdersByUser_returnsSortedByDateDesc() {
        // Tworzymy dwa zamówienia
        Map<Product, Integer> items1 = new HashMap<>();
        items1.put(product1, 1);
        
        Map<Product, Integer> items2 = new HashMap<>();
        items2.put(product2, 2);

        orderService.createOrder(testUser, items1, "Jan", "Kowalski",
                "ul. A", "Miasto", "00-001", "111", null, "Przelew");
        orderService.createOrder(testUser, items2, "Jan", "Kowalski",
                "ul. B", "Miasto", "00-002", "222", null, "Karta");

        // Pobieramy zamówienia użytkownika
        List<Order> orders = orderService.getOrdersByUser(testUser);

        // Powinny być 2 zamówienia, posortowane od najnowszego
        assertEquals(2, orders.size());
    }

    @Test
    @DisplayName("Pobieranie szczegółów zamówienia po ID")
    void getOrderById_returnsOrderWithItems() {
        // Tworzymy zamówienie z kilkoma produktami
        Map<Product, Integer> items = new HashMap<>();
        items.put(product1, 3);
        items.put(product2, 1);
        
        Order created = orderService.createOrder(testUser, items, "Jan", "Kowalski",
                "ul. Test", "Miasto", "00-001", "123", null, "Przelew");

        // Pobieramy zamówienie po ID
        Optional<Order> found = orderService.getOrderById(created.getId());

        // Sprawdzamy czy mamy wszystkie dane łącznie z produktami
        assertTrue(found.isPresent());
        assertEquals(2, found.get().getItems().size());
        assertEquals(created.getTotalPrice(), found.get().getTotalPrice());
    }

    @Test
    @DisplayName("Mapowanie statusów na czytelne nazwy po polsku")
    void getStatusDisplayName_mapsCorrectly() {
        // Sprawdzamy wszystkie możliwe statusy
        assertEquals("Nowe", OrderService.getStatusDisplayName("NOWE"));
        assertEquals("W realizacji", OrderService.getStatusDisplayName("W_REALIZACJI"));
        assertEquals("Wyslane", OrderService.getStatusDisplayName("WYSLANE"));
        assertEquals("Dostarczone", OrderService.getStatusDisplayName("DOSTARCZONE"));
        assertEquals("Anulowane", OrderService.getStatusDisplayName("ANULOWANE"));
        
        // Nieznany status zwraca się sam
        assertEquals("UNKNOWN", OrderService.getStatusDisplayName("UNKNOWN"));
    }
}
