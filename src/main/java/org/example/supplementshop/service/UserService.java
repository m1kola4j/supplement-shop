package org.example.supplementshop.service;

import org.example.supplementshop.model.User;
import org.example.supplementshop.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Serwis do obsługi użytkowników.
 * Zawiera logikę biznesową dla operacji na użytkownikach.
 */
@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Rejestruje nowego użytkownika.
     */
    public User registerUser(String email, String password, String firstName, String lastName) {
        if (userRepository.existsByEmail(email)) {
            throw new RuntimeException("Użytkownik z tym emailem już istnieje");
        }
        
        User user = new User();
        user.setEmail(email);
        user.setPassword(password);
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setRole("USER");
        
        return userRepository.save(user);
    }

    /**
     * Znajduje użytkownika po emailu.
     */
    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    /**
     * Pobiera wszystkich użytkowników.
     */
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    /**
     * Pobiera użytkownika po ID.
     */
    public Optional<User> getUserById(Long id) {
        return userRepository.findById(id);
    }
}
