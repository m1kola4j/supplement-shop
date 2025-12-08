package org.example.supplementshop.config;

import org.example.supplementshop.model.Product;
import org.example.supplementshop.model.User;
import org.example.supplementshop.repository.ProductRepository;
import org.example.supplementshop.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Inicjalizator danych testowych.
 * Dodaje przykładowe produkty i użytkowników przy starcie aplikacji.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public DataInitializer(ProductRepository productRepository, UserRepository userRepository) {
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    @Override
    public void run(String... args) {
        if (productRepository.count() == 0) {
            createProducts();
        }
        
        if (userRepository.count() == 0) {
            createUsers();
        }
    }

    private void createProducts() {
        // Białko
        productRepository.save(new Product(null, "Białko Serwatkowe WPC 700g", 
            "Koncentrat białka serwatkowego 80%. Idealne po treningu. Opakowanie 700g.", 
            new BigDecimal("60.00"), "Białko", 50));
            
        productRepository.save(new Product(null, "Izolat Białka WPI 700g", 
            "Izolat białka serwatkowego 90%. Minimalna zawartość tłuszczu. Opakowanie 700g.", 
            new BigDecimal("70.00"), "Białko", 40));
            
        productRepository.save(new Product(null, "Gainer 2kg", 
            "Wysokokaloryczny gainer dla osób chcących przybrać na masie. Opakowanie 2kg.", 
            new BigDecimal("90.00"), "Białko", 35));

        // Kreatyna
        productRepository.save(new Product(null, "Kreatyna Monohydrat 500g", 
            "Najpopularniejsza forma kreatyny. Zwiększa siłę i masę mięśniową. Opakowanie 500g.", 
            new BigDecimal("50.00"), "Kreatyna", 100));

        // Aminokwasy
        productRepository.save(new Product(null, "BCAA 2:1:1 400g", 
            "Aminokwasy rozgałęzione. Wspierają regenerację mięśni. Opakowanie 400g.", 
            new BigDecimal("65.00"), "Aminokwasy", 75));
            
        productRepository.save(new Product(null, "Glutamina 500g", 
            "Aminokwas wspierający regenerację i odporność. Opakowanie 500g.", 
            new BigDecimal("55.00"), "Aminokwasy", 60));
            
        productRepository.save(new Product(null, "EAA 400g", 
            "Pełne spektrum aminokwasów egzogennych. Lepsza regeneracja. Opakowanie 400g.", 
            new BigDecimal("85.00"), "Aminokwasy", 45));

        // Pre-workout
        productRepository.save(new Product(null, "Pre-Workout Extreme 400g", 
            "Przedtreningówka z kofeiną i beta-alaniną. Maksymalna energia! Opakowanie 400g.", 
            new BigDecimal("80.00"), "Pre-workout", 60));
            
        productRepository.save(new Product(null, "Citrulina Malat 300g", 
            "Poprawia pompę mięśniową i wydolność. Opakowanie 300g.", 
            new BigDecimal("65.00"), "Pre-workout", 55));
            
        productRepository.save(new Product(null, "Beta-Alanina 250g", 
            "Zwiększa wytrzymałość i opóźnia zmęczenie. Opakowanie 250g.", 
            new BigDecimal("45.00"), "Pre-workout", 70));

        // Witaminy
        productRepository.save(new Product(null, "Witamina D3 4000IU 120 kaps.", 
            "Wspiera układ odpornościowy i zdrowie kości. 120 kapsułek.", 
            new BigDecimal("29.99"), "Witaminy", 200));
            
        productRepository.save(new Product(null, "ZMA - Cynk Magnez B6 120 kaps.", 
            "Wspiera poziom testosteronu i jakość snu. 120 kapsułek.", 
            new BigDecimal("39.99"), "Witaminy", 120));
            
        productRepository.save(new Product(null, "Magnez + B6 120 kaps.", 
            "Wspiera układ nerwowy i redukuje zmęczenie. 120 kapsułek.", 
            new BigDecimal("25.00"), "Witaminy", 150));

        // Zdrowie
        productRepository.save(new Product(null, "Omega 3 EPA/DHA 90 kaps.", 
            "Kwasy tłuszczowe omega-3. Wspierają pracę serca i mózgu. 90 kapsułek.", 
            new BigDecimal("49.99"), "Zdrowie", 150));
            
        productRepository.save(new Product(null, "Ashwagandha 120 kaps.", 
            "Adaptogen redukujący stres i wspierający regenerację. 120 kapsułek.", 
            new BigDecimal("35.00"), "Zdrowie", 80));

        // Energia
        productRepository.save(new Product(null, "Kofeina 200mg 100 kaps.", 
            "Czysta kofeina w kapsułkach. Szybki zastrzyk energii. 100 kapsułek.", 
            new BigDecimal("20.00"), "Energia", 200));
    }

    private void createUsers() {
        User admin = new User();
        admin.setEmail("admin@shop.pl");
        admin.setPassword("admin123");
        admin.setFirstName("Admin");
        admin.setLastName("Sklepu");
        admin.setRole("ADMIN");
        userRepository.save(admin);
        
        User user = new User();
        user.setEmail("jan@kowalski.pl");
        user.setPassword("user123");
        user.setFirstName("Jan");
        user.setLastName("Kowalski");
        user.setRole("USER");
        userRepository.save(user);
    }
}
