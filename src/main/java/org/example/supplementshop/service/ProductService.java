package org.example.supplementshop.service;

import org.example.supplementshop.model.Product;
import org.example.supplementshop.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Serwis do obsługi produktów.
 * Zawiera logikę biznesową dla operacji na produktach.
 */
@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    /**
     * Pobiera wszystkie produkty.
     */
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    /**
     * Pobiera produkt po ID.
     */
    public Optional<Product> getProductById(Long id) {
        return productRepository.findById(id);
    }

    /**
     * Zapisuje lub aktualizuje produkt.
     */
    public Product saveProduct(Product product) {
        return productRepository.save(product);
    }

    /**
     * Usuwa produkt po ID.
     */
    public void deleteProduct(Long id) {
        productRepository.deleteById(id);
    }

    /**
     * Pobiera produkty po kategorii.
     */
    public List<Product> getProductsByCategory(String category) {
        return productRepository.findByCategory(category);
    }

    /**
     * Wyszukuje produkty po nazwie.
     */
    public List<Product> searchProducts(String name) {
        return productRepository.findByNameContainingIgnoreCase(name);
    }
}
