package org.example.supplementshop.service;

import org.example.supplementshop.model.User;
import org.example.supplementshop.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Testy jednostkowe dla serwisu użytkowników.
 * Sprawdzamy rejestrację, zmianę ról i blokowanie kont.
 */
@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    private User testUser;

    @BeforeEach
    void setUp() {
        // Tworzymy użytkownika testowego
        testUser = new User();
        testUser.setId(1L);
        testUser.setEmail("test@example.com");
        testUser.setPassword("encodedPassword");
        testUser.setFirstName("Jan");
        testUser.setLastName("Kowalski");
        testUser.setRole("USER");
        testUser.setBlocked(false);
    }

    @Test
    @DisplayName("Rejestracja nowego użytkownika - wszystko OK")
    void registerUser_withValidData_createsUser() {
        // Email nie jest zajęty
        when(userRepository.existsByEmail("nowy@example.com")).thenReturn(false);
        // Hasło zostanie zahashowane
        when(passwordEncoder.encode("haslo123")).thenReturn("encodedPassword");
        // Symulujemy zapis do bazy
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(2L);
            return user;
        });

        User result = userService.registerUser("nowy@example.com", "haslo123", "Adam", "Nowak");

        // Sprawdzamy czy user został poprawnie utworzony
        assertNotNull(result);
        assertEquals("nowy@example.com", result.getEmail());
        assertEquals("encodedPassword", result.getPassword()); // hasło zahashowane!
        assertEquals("Adam", result.getFirstName());
        assertEquals("USER", result.getRole()); // domyślna rola
        assertFalse(result.isBlocked()); // nie zablokowany
    }

    @Test
    @DisplayName("Rejestracja z zajętym emailem - rzuca wyjątek")
    void registerUser_withExistingEmail_throwsException() {
        // Email jest już zajęty
        when(userRepository.existsByEmail("test@example.com")).thenReturn(true);

        // Próba rejestracji powinna rzucić wyjątek
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            userService.registerUser("test@example.com", "haslo123", "Jan", "Kowalski");
        });

        assertEquals("Użytkownik z tym adresem email już istnieje", exception.getMessage());
        // Upewniamy się że nic nie zostało zapisane
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Zmiana roli użytkownika na ADMIN")
    void updateUserRole_changesRoleSuccessfully() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User result = userService.updateUserRole(1L, "ADMIN");

        // Sprawdzamy czy rola się zmieniła
        assertEquals("ADMIN", result.getRole());
    }

    @Test
    @DisplayName("Blokowanie aktywnego użytkownika")
    void toggleUserBlocked_blocksActiveUser() {
        // User jest odblokowany
        testUser.setBlocked(false);
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User result = userService.toggleUserBlocked(1L);

        // Teraz powinien być zablokowany
        assertTrue(result.isBlocked());
    }

    @Test
    @DisplayName("Odblokowanie zablokowanego użytkownika")
    void toggleUserBlocked_unblocksBlockedUser() {
        // User jest zablokowany
        testUser.setBlocked(true);
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User result = userService.toggleUserBlocked(1L);

        // Teraz powinien być odblokowany
        assertFalse(result.isBlocked());
    }

    @Test
    @DisplayName("Wyszukiwanie użytkownika po emailu")
    void findByEmail_returnsUserWhenExists() {
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(testUser));

        Optional<User> result = userService.findByEmail("test@example.com");

        assertTrue(result.isPresent());
        assertEquals("Jan", result.get().getFirstName());
    }
}
