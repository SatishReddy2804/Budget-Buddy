package com.budgetbuddy.platform.security;

import com.budgetbuddy.platform.user.model.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.env.MockEnvironment;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;

class SecurityAndAuthTest {

    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Test
    @DisplayName("Should securely hash passwords with BCrypt and match correctly")
    void shouldHashPasswordWithBcrypt() {
        String rawPassword = "StrongSecretPassword123!";
        String encoded = passwordEncoder.encode(rawPassword);

        assertNotEquals(rawPassword, encoded);
        assertTrue(passwordEncoder.matches(rawPassword, encoded));
        assertFalse(passwordEncoder.matches("WrongPassword", encoded));
    }

    @Test
    @DisplayName("UserPrincipal should correctly wrap user details and roles")
    void shouldCreateUserPrincipal() {
        User user = User.builder()
                .id(1L)
                .email("test@budgetbuddy.app")
                .passwordHash("hashed")
                .firstName("Satish")
                .lastName("Reddy")
                .role("ROLE_USER")
                .build();

        UserPrincipal principal = UserPrincipal.create(user);

        assertEquals("test@budgetbuddy.app", principal.getUsername());
        assertEquals(1L, principal.getId());
        assertEquals(1, principal.getAuthorities().size());
        assertEquals("ROLE_USER", principal.getAuthorities().iterator().next().getAuthority());
        assertTrue(principal.isEnabled());
    }

    @Test
    @DisplayName("JwtTokenProvider should fail fast in prod profile when secret is known dev fallback or empty")
    void shouldRejectInsecureJwtSecretInProd() {
        MockEnvironment prodEnv = new MockEnvironment().withProperty("spring.profiles.active", "prod");
        prodEnv.setActiveProfiles("prod");

        String devFallback = "404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970";
        assertThrows(IllegalStateException.class, () -> new JwtTokenProvider(devFallback, 86400000L, prodEnv));
        assertThrows(IllegalStateException.class, () -> new JwtTokenProvider("", 86400000L, prodEnv));
    }

    @Test
    @DisplayName("JwtTokenProvider should generate and validate tokens with strong secret")
    void shouldGenerateAndValidateJwtToken() {
        MockEnvironment devEnv = new MockEnvironment();
        devEnv.setActiveProfiles("dev");

        JwtTokenProvider provider = new JwtTokenProvider(
                "9f8e7d6c5b4a39281706f5e4d3c2b1a09f8e7d6c5b4a39281706f5e4d3c2b1a0",
                86400000L,
                devEnv
        );

        User user = User.builder()
                .id(42L)
                .email("user@budgetbuddy.app")
                .passwordHash("hashed")
                .firstName("Aarav")
                .lastName("Patel")
                .role("ROLE_USER")
                .build();

        String token = provider.generateToken(UserPrincipal.create(user));
        assertTrue(provider.validateToken(token));
        assertEquals("user@budgetbuddy.app", provider.getUsernameFromToken(token));
        assertEquals(42L, provider.getUserIdFromToken(token));
    }
}
