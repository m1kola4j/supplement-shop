package org.example.supplementshop.config;

import org.example.supplementshop.model.Product;
import org.example.supplementshop.model.User;
import org.example.supplementshop.repository.ProductRepository;
import org.example.supplementshop.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Inicjalizator danych testowych.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(ProductRepository productRepository, UserRepository userRepository, 
                          PasswordEncoder passwordEncoder) {
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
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
        productRepository.save(new Product(null, "Bialko Serwatkowe WPC 700g", 
            "Koncentrat bialka serwatkowego 80%. Idealne po treningu. Opakowanie 700g.", 
            new BigDecimal("60.00"), "Bialko", 50));
            
        productRepository.save(new Product(null, "Izolat Bialka WPI 700g", 
            "Izolat bialka serwatkowego 90%. Minimalna zawartosc tluszczu. Opakowanie 700g.", 
            new BigDecimal("70.00"), "Bialko", 40));
            
        productRepository.save(new Product(null, "Gainer 2kg", 
            "Wysokokaloryczny gainer dla osob chcacych przybrac na masie. Opakowanie 2kg.", 
            new BigDecimal("90.00"), "Bialko", 35));

        productRepository.save(new Product(null, "Kreatyna Monohydrat 500g", 
            "Najpopularniejsza forma kreatyny. Zwieksza sile i mase miesniowa. Opakowanie 500g.", 
            new BigDecimal("50.00"), "Kreatyna", 100));

        productRepository.save(new Product(null, "BCAA 2:1:1 400g", 
            "Aminokwasy rozgalezione. Wspieraja regeneracje miesni. Opakowanie 400g.", 
            new BigDecimal("65.00"), "Aminokwasy", 75));
            
        productRepository.save(new Product(null, "Glutamina 500g", 
            "Aminokwas wspierajacy regeneracje i odpornosc. Opakowanie 500g.", 
            new BigDecimal("55.00"), "Aminokwasy", 60));
            
        productRepository.save(new Product(null, "EAA 400g", 
            "Pelne spektrum aminokwasow egzogennych. Lepsza regeneracja. Opakowanie 400g.", 
            new BigDecimal("85.00"), "Aminokwasy", 45));

        productRepository.save(new Product(null, "Pre-Workout Extreme 400g", 
            "Przedtreningowka z kofeina i beta-alanina. Maksymalna energia! Opakowanie 400g.", 
            new BigDecimal("80.00"), "Pre-workout", 60));
            
        productRepository.save(new Product(null, "Citrulina Malat 300g", 
            "Poprawia pompe miesniowa i wydolnosc. Opakowanie 300g.", 
            new BigDecimal("65.00"), "Pre-workout", 55));
            
        productRepository.save(new Product(null, "Beta-Alanina 250g", 
            "Zwieksza wytrzymalosc i opoznia zmeczenie. Opakowanie 250g.", 
            new BigDecimal("45.00"), "Pre-workout", 70));

        productRepository.save(new Product(null, "Witamina D3 4000IU 120 kaps.", 
            "Wspiera uklad odpornosciowy i zdrowie kosci. 120 kapsulek.", 
            new BigDecimal("29.99"), "Witaminy", 200));
            
        productRepository.save(new Product(null, "ZMA - Cynk Magnez B6 120 kaps.", 
            "Wspiera poziom testosteronu i jakosc snu. 120 kapsulek.", 
            new BigDecimal("39.99"), "Witaminy", 120));
            
        productRepository.save(new Product(null, "Magnez + B6 120 kaps.", 
            "Wspiera uklad nerwowy i redukuje zmeczenie. 120 kapsulek.", 
            new BigDecimal("25.00"), "Witaminy", 150));

        productRepository.save(new Product(null, "Omega 3 EPA/DHA 90 kaps.", 
            "Kwasy tluszczowe omega-3. Wspieraja prace serca i mozgu. 90 kapsulek.", 
            new BigDecimal("49.99"), "Zdrowie", 150));
            
        productRepository.save(new Product(null, "Ashwagandha 120 kaps.", 
            "Adaptogen redukujacy stres i wspierajacy regeneracje. 120 kapsulek.", 
            new BigDecimal("35.00"), "Zdrowie", 80));

        productRepository.save(new Product(null, "Kofeina 200mg 100 kaps.", 
            "Czysta kofeina w kapsulikach. Szybki zastrzyk energii. 100 kapsulek.", 
            new BigDecimal("20.00"), "Energia", 200));
    }

    private void createUsers() {
        User admin = new User();
        admin.setEmail("admin@shop.pl");
        admin.setPassword(passwordEncoder.encode("admin123"));
        admin.setFirstName("Admin");
        admin.setLastName("Sklepu");
        admin.setRole("ADMIN");
        admin.setBlocked(false);
        userRepository.save(admin);
        
        User user = new User();
        user.setEmail("jan@kowalski.pl");
        user.setPassword(passwordEncoder.encode("user123"));
        user.setFirstName("Jan");
        user.setLastName("Kowalski");
        user.setRole("USER");
        user.setBlocked(false);
        userRepository.save(user);
    }
}
