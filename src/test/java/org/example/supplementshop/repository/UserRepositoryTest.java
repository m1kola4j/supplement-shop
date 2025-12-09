package org.example.supplementshop.repository;

import org.example.supplementshop.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testy integracyjne dla repozytorium użytkowników.
 * Sprawdzamy czy operacje na bazie działają poprawnie.
 */
@DataJpaTest
@ActiveProfiles("test")
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    private User testUser;

    @BeforeEach
    void setUp() {
        // Czyścimy bazę i dodajemy użytkownika testowego
        userRepository.deleteAll();
        
        testUser = new User();
        testUser.setEmail("jan@example.com");
        testUser.setPassword("encodedPassword");
        testUser.setFirstName("Jan");
        testUser.setLastName("Kowalski");
        testUser.setRole("USER");
        testUser.setBlocked(false);
        
        userRepository.save(testUser);
    }

    @Test
    @DisplayName("Zapis użytkownika i wyszukiwanie po emailu")
    void saveAndFindByEmail_worksCorrectly() {
        // Tworzymy nowego użytkownika
        User newUser = new User();
        newUser.setEmail("anna@example.com");
        newUser.setPassword("password123");
        newUser.setFirstName("Anna");
        newUser.setLastName("Nowak");
        newUser.setRole("USER");
        newUser.setBlocked(false);
        
        // Zapisujemy i szukamy po emailu
        userRepository.save(newUser);
        Optional<User> found = userRepository.findByEmail("anna@example.com");

        assertTrue(found.isPresent());
        assertEquals("Anna", found.get().getFirstName());
        assertEquals("Nowak", found.get().getLastName());
    }

    @Test
    @DisplayName("Sprawdzanie czy email istnieje - email zajęty")
    void existsByEmail_whenExists_returnsTrue() {
        boolean exists = userRepository.existsByEmail("jan@example.com");

        assertTrue(exists);
    }

    @Test
    @DisplayName("Sprawdzanie czy email istnieje - email wolny")
    void existsByEmail_whenNotExists_returnsFalse() {
        boolean exists = userRepository.existsByEmail("nieistniejacy@example.com");

        assertFalse(exists);
    }

    @Test
    @DisplayName("Wyszukiwanie nieistniejącego użytkownika zwraca pusty Optional")
    void findByEmail_whenNotExists_returnsEmpty() {
        Optional<User> result = userRepository.findByEmail("nieistniejacy@example.com");

        assertFalse(result.isPresent());
    }

    @Test
    @DisplayName("Data utworzenia jest automatycznie ustawiana przy zapisie")
    void createdAt_isSetAutomatically() {
        // Tworzymy nowego użytkownika bez daty
        User newUser = new User();
        newUser.setEmail("nowy@example.com");
        newUser.setPassword("password");
        newUser.setFirstName("Nowy");
        newUser.setLastName("User");
        newUser.setRole("USER");
        newUser.setBlocked(false);

        // Po zapisie data powinna być ustawiona automatycznie
        User saved = userRepository.save(newUser);

        assertNotNull(saved.getCreatedAt());
    }

    @Test
    @DisplayName("Aktualizacja danych użytkownika działa poprawnie")
    void updateUser_changesArePersisted() {
        // Zmieniamy dane
        testUser.setFirstName("Janusz");
        testUser.setRole("ADMIN");

        // Zapisujemy i sprawdzamy
        userRepository.save(testUser);
        Optional<User> found = userRepository.findByEmail("jan@example.com");

        assertTrue(found.isPresent());
        assertEquals("Janusz", found.get().getFirstName());
        assertEquals("ADMIN", found.get().getRole());
    }
}
