package org.example.supplementshop.repository;

import org.example.supplementshop.model.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testy integracyjne dla repozytorium produktów.
 * Używamy prawdziwej bazy H2 w pamięci - sprawdzamy czy JPA działa poprawnie.
 */
@DataJpaTest
@ActiveProfiles("test")
class ProductRepositoryTest {

    @Autowired
    private ProductRepository productRepository;

    private Product product1;
    private Product product2;
    private Product product3;

    @BeforeEach
    void setUp() {
        // Czyścimy bazę i dodajemy testowe produkty
        productRepository.deleteAll();
        
        product1 = new Product(null, "Witamina C 1000mg", "Wspiera odporność organizmu", 
                new BigDecimal("29.99"), "Witaminy", 100);
        product2 = new Product(null, "Witamina D3", "Wspiera kości i zęby", 
                new BigDecimal("24.99"), "Witaminy", 150);
        product3 = new Product(null, "Omega-3", "Kwasy tłuszczowe omega-3", 
                new BigDecimal("49.99"), "Suplementy", 50);
        
        productRepository.save(product1);
        productRepository.save(product2);
        productRepository.save(product3);
    }

    @Test
    @DisplayName("Zapis i odczyt produktu z bazy")
    void saveAndFind_worksCorrectly() {
        // Tworzymy nowy produkt
        Product newProduct = new Product(null, "Magnez", "Wspiera mięśnie", 
                new BigDecimal("19.99"), "Minerały", 200);
        
        // Zapisujemy i sprawdzamy czy można go odczytać
        Product saved = productRepository.save(newProduct);
        Optional<Product> found = productRepository.findById(saved.getId());

        assertTrue(found.isPresent());
        assertEquals("Magnez", found.get().getName());
        assertEquals(new BigDecimal("19.99"), found.get().getPrice());
        assertEquals("Minerały", found.get().getCategory());
    }

    @Test
    @DisplayName("Filtrowanie produktów po kategorii")
    void findByCategory_returnsCorrectProducts() {
        // Szukamy witamin i suplementów osobno
        List<Product> vitamins = productRepository.findByCategory("Witaminy");
        List<Product> supplements = productRepository.findByCategory("Suplementy");

        // Mamy 2 witaminy i 1 suplement
        assertEquals(2, vitamins.size());
        assertTrue(vitamins.stream().allMatch(p -> p.getCategory().equals("Witaminy")));
        
        assertEquals(1, supplements.size());
        assertEquals("Omega-3", supplements.get(0).getName());
    }

    @Test
    @DisplayName("Wyszukiwanie produktów po fragmencie nazwy")
    void findByNameContaining_ignoresCase() {
        // Szukamy "witamina" małymi literami - powinno znaleźć obie
        List<Product> vitaminProducts = productRepository.findByNameContainingIgnoreCase("witamina");
        // Szukamy "OMEGA" wielkimi literami
        List<Product> omegaProducts = productRepository.findByNameContainingIgnoreCase("OMEGA");

        assertEquals(2, vitaminProducts.size());
        assertEquals(1, omegaProducts.size());
        assertEquals("Omega-3", omegaProducts.get(0).getName());
    }

    @Test
    @DisplayName("Wyszukiwanie w nieistniejącej kategorii zwraca pustą listę")
    void findByCategory_nonExisting_returnsEmpty() {
        List<Product> result = productRepository.findByCategory("Nieistniejąca");

        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("Usuwanie produktu z bazy")
    void deleteProduct_removesFromDatabase() {
        // Zapisujemy ID przed usunięciem
        Long productId = product1.getId();
        assertTrue(productRepository.findById(productId).isPresent());

        // Usuwamy
        productRepository.deleteById(productId);

        // Sprawdzamy że zniknął
        assertFalse(productRepository.findById(productId).isPresent());
        assertEquals(2, productRepository.count()); // zostały 2 produkty
    }
}
