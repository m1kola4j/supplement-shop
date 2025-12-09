package org.example.supplementshop.service;

import org.example.supplementshop.model.Product;
import org.example.supplementshop.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Testy jednostkowe dla serwisu produktów.
 * Mockujemy repozytorium żeby testować samą logikę serwisu.
 */
@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    private Product product1;
    private Product product2;

    @BeforeEach
    void setUp() {
        // Przygotowujemy testowe produkty przed każdym testem
        product1 = new Product(1L, "Witamina C", "Wspiera odporność", 
                new BigDecimal("29.99"), "Witaminy", 100);
        product2 = new Product(2L, "Omega-3", "Kwasy tłuszczowe", 
                new BigDecimal("49.99"), "Suplementy", 50);
    }

    @Test
    @DisplayName("Pobieranie wszystkich produktów zwraca pełną listę")
    void getAllProducts_returnsAllProducts() {
        // Mockujemy odpowiedź repozytorium
        when(productRepository.findAll()).thenReturn(Arrays.asList(product1, product2));

        // Wywołujemy metodę serwisu
        List<Product> products = productService.getAllProducts();

        // Sprawdzamy czy dostaliśmy oba produkty
        assertEquals(2, products.size());
        assertTrue(products.contains(product1));
        assertTrue(products.contains(product2));
        verify(productRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Wyszukiwanie produktu po ID - produkt istnieje")
    void getProductById_whenExists_returnsProduct() {
        // Symulujemy że produkt jest w bazie
        when(productRepository.findById(1L)).thenReturn(Optional.of(product1));

        Optional<Product> result = productService.getProductById(1L);

        // Sprawdzamy czy znaleźliśmy właściwy produkt
        assertTrue(result.isPresent());
        assertEquals("Witamina C", result.get().getName());
        assertEquals(new BigDecimal("29.99"), result.get().getPrice());
    }

    @Test
    @DisplayName("Wyszukiwanie produktu po ID - produkt nie istnieje")
    void getProductById_whenNotExists_returnsEmpty() {
        // Symulujemy brak produktu w bazie
        when(productRepository.findById(999L)).thenReturn(Optional.empty());

        Optional<Product> result = productService.getProductById(999L);

        // Powinniśmy dostać pusty Optional
        assertFalse(result.isPresent());
    }

    @Test
    @DisplayName("Zapisywanie nowego produktu działa poprawnie")
    void saveProduct_createsNewProduct() {
        // Nowy produkt bez ID (jeszcze nie zapisany)
        Product newProduct = new Product(null, "Magnez", "Wspiera mięśnie", 
                new BigDecimal("19.99"), "Minerały", 200);
        
        // Po zapisie dostanie ID
        Product savedProduct = new Product(3L, "Magnez", "Wspiera mięśnie", 
                new BigDecimal("19.99"), "Minerały", 200);
        
        when(productRepository.save(newProduct)).thenReturn(savedProduct);

        Product result = productService.saveProduct(newProduct);

        // Sprawdzamy czy produkt został zapisany z nowym ID
        assertNotNull(result.getId());
        assertEquals("Magnez", result.getName());
    }

    @Test
    @DisplayName("Filtrowanie produktów po kategorii działa")
    void getProductsByCategory_returnsFilteredProducts() {
        // Mockujemy zwrócenie tylko witamin
        when(productRepository.findByCategory("Witaminy")).thenReturn(Arrays.asList(product1));

        List<Product> result = productService.getProductsByCategory("Witaminy");

        // Sprawdzamy czy dostaliśmy tylko witaminy
        assertEquals(1, result.size());
        assertEquals("Witamina C", result.get(0).getName());
    }
}
