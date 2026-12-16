package com.example.billtracker.auth;

import java.time.Clock;
import java.time.Instant;
import java.util.Locale;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.billtracker.auth.AuthDtos.LoginRequest;
import com.example.billtracker.auth.AuthDtos.RegisterRequest;
import com.example.billtracker.auth.AuthDtos.TokenResponse;
import com.example.billtracker.auth.AuthDtos.UserResponse;

@Service
@Transactional
public class AuthService {

    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final Clock clock;

    public AuthService(UserRepository users, PasswordEncoder passwordEncoder,
                       JwtService jwtService, Clock clock) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.clock = clock;
    }

    public UserResponse register(RegisterRequest request) {
        String email = normalize(request.email());
        if (users.existsByEmail(email)) {
            throw new EmailAlreadyRegisteredException();
        }
        User user = users.save(new User(
                email,
                passwordEncoder.encode(request.password()), // hash, never store the raw password
                Instant.now(clock)));
        return new UserResponse(user.getId(), user.getEmail());
    }

    @Transactional(readOnly = true)
    public TokenResponse login(LoginRequest request) {
        User user = users.findByEmail(normalize(request.email()))
                .orElseThrow(InvalidCredentialsException::new);
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new InvalidCredentialsException();
        }
        return new TokenResponse(jwtService.createToken(user), "Bearer", jwtService.expiresInSeconds());
    }

    // "Anna@Example.com " and "anna@example.com" are the same person.
    private static String normalize(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
