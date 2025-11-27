package com.kwed.user;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
@TestPropertySource(properties = {
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.flyway.enabled=false"
})
class UserRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private UserRepository userRepository;

    @Test
    void findByEmail_Found() {
        // Before: Database contains user with email "test@example.com"
        User user = new User();
        user.setName("Test User");
        user.setEmail("test@example.com");
        user.setPhone("+1234567890");
        user.setPasswordHash("hashed");
        user.setRole("USER");
        entityManager.persistAndFlush(user);

        // Action: Call findByEmail("test@example.com")
        Optional<User> result = userRepository.findByEmail("test@example.com");

        // Intended Outcome: Returns Optional<User> with matching user
        assertTrue(result.isPresent());
        assertEquals("test@example.com", result.get().getEmail());
        assertEquals("Test User", result.get().getName());
    }

    @Test
    void findByEmail_NotFound() {
        // Before: Database empty or no user with email "nonexistent@example.com"
        // (empty database)

        // Action: Call findByEmail("nonexistent@example.com")
        Optional<User> result = userRepository.findByEmail("nonexistent@example.com");

        // Intended Outcome: Returns Optional.empty()
        assertTrue(result.isEmpty());
    }

    @Test
    void existsByEmail_True_WhenEmailExists() {
        // Before: User exists with email
        User user = new User();
        user.setName("Test User");
        user.setEmail("existing@example.com");
        user.setPhone("+1234567890");
        user.setPasswordHash("hashed");
        user.setRole("USER");
        entityManager.persistAndFlush(user);

        // Action: Call existsByEmail
        boolean exists = userRepository.existsByEmail("existing@example.com");

        // Intended Outcome: Returns true
        assertTrue(exists);
    }

    @Test
    void existsByEmail_False_WhenEmailDoesNotExist() {
        // Before: Empty database

        // Action: Call existsByEmail
        boolean exists = userRepository.existsByEmail("nonexistent@example.com");

        // Intended Outcome: Returns false
        assertFalse(exists);
    }
}

