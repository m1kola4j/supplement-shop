package org.example.supplementshop.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import org.example.supplementshop.model.Product;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Serwis do eksportu danych do różnych formatów.
 */
@Service
public class ExportService {

    private final ProductService productService;
    private final ObjectMapper objectMapper;

    public ExportService(ProductService productService) {
        this.productService = productService;
        this.objectMapper = new ObjectMapper();
        this.objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
    }

    /**
     * Eksportuje wszystkie produkty do formatu JSON.
     */
    public InputStream exportProductsToJson() {
        try {
            List<Product> products = productService.getAllProducts();
            String json = objectMapper.writeValueAsString(products);
            return new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) {
            throw new RuntimeException("Błąd podczas eksportu do JSON", e);
        }
    }

    /**
     * Eksportuje wszystkie produkty do formatu CSV.
     */
    public InputStream exportProductsToCsv() {
        List<Product> products = productService.getAllProducts();
        StringBuilder csv = new StringBuilder();
        
        // Nagłówki
        csv.append("ID;Nazwa;Opis;Cena;Kategoria;Stan magazynowy\n");
        
        // Dane
        for (Product product : products) {
            csv.append(product.getId()).append(";");
            csv.append(escapeCsv(product.getName())).append(";");
            csv.append(escapeCsv(product.getDescription())).append(";");
            csv.append(product.getPrice()).append(";");
            csv.append(escapeCsv(product.getCategory())).append(";");
            csv.append(product.getStockQuantity()).append("\n");
        }
        
        return new ByteArrayInputStream(csv.toString().getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Escapuje wartość dla formatu CSV (zamienia " na "").
     */
    private String escapeCsv(String value) {
        if (value == null) {
            return "";
        }
        // Zamień cudzysłowy i otocz wartość cudzysłowami jeśli zawiera separator
        if (value.contains(";") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}
