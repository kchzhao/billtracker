package com.example.billtracker.auth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import com.example.billtracker.auth.AuthDtos.LoginRequest;
import com.example.billtracker.auth.AuthDtos.RegisterRequest;
import com.example.billtracker.auth.AuthDtos.TokenResponse;
import com.example.billtracker.auth.AuthDtos.UserResponse;

@SpringBootTest
@Testcontainers
class AuthServiceIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:16");

    private static final String PASSWORD = "correct-horse-battery";

    @Autowired
    AuthService auth;

    @Autowired
    UserRepository users;

    @Autowired
    JwtDecoder jwtDecoder;

    @BeforeEach
    void cleanDatabase() {
        users.deleteAll();
    }

    @Test
    void registerStoresAHashNotThePassword() {
        UserResponse created = auth.register(new RegisterRequest("anna@example.com", PASSWORD));

        User saved = users.findById(created.id()).orElseThrow();
        assertNotEquals(PASSWORD, saved.getPasswordHash());
        assertTrue(saved.getPasswordHash().startsWith("$2")); // BCrypt hashes start with $2
    }

    @Test
    void registerNormalizesEmail() {
        UserResponse created = auth.register(new RegisterRequest("  Anna@Example.COM ", PASSWORD));

        assertEquals("anna@example.com", created.email());
    }

    @Test
    void registeringSameEmailTwiceIsRejected() {
        auth.register(new RegisterRequest("anna@example.com", PASSWORD));

        assertThrows(EmailAlreadyRegisteredException.class,
                () -> auth.register(new RegisterRequest("ANNA@example.com", PASSWORD)));
    }

    @Test
    void loginReturnsTokenForTheRightUser() {
        UserResponse created = auth.register(new RegisterRequest("anna@example.com", PASSWORD));

        TokenResponse token = auth.login(new LoginRequest("anna@example.com", PASSWORD));

        Jwt jwt = jwtDecoder.decode(token.token());
        assertEquals(String.valueOf(created.id()), jwt.getSubject());
        assertEquals("Bearer", token.tokenType());
    }

    @Test
    void loginFailsForWrongPasswordAndUnknownEmail() {
        auth.register(new RegisterRequest("anna@example.com", PASSWORD));

        assertThrows(InvalidCredentialsException.class,
                () -> auth.login(new LoginRequest("anna@example.com", "wrong-password-123")));
        assertThrows(InvalidCredentialsException.class,
                () -> auth.login(new LoginRequest("nobody@example.com", PASSWORD)));
    }
}
