package com.stk.auth_service.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.stk.auth_service.dto.LoginRequest;
import com.stk.auth_service.dto.RegisterRequest;
import com.stk.auth_service.model.AppUser;
import com.stk.auth_service.repository.UserRepository;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {
    @Mock private UserRepository userRepository;
    @Mock private JwtService jwtService;
    @Mock private PasswordEncoder passwordEncoder;
    @InjectMocks private AuthService authService;

    @Test
    void registerHashesPasswordAndReturnsToken() {
        when(userRepository.existsByEmailIgnoreCase("agent@example.com")).thenReturn(false);
        when(passwordEncoder.encode("securepass")).thenReturn("hashed-password");
        when(userRepository.save(any(AppUser.class))).thenAnswer(invocation -> {
            AppUser user = invocation.getArgument(0);
            user.setId(UUID.randomUUID());
            return user;
        });
        when(jwtService.createToken(any())).thenReturn("signed-token");
        when(jwtService.getExpirationSeconds()).thenReturn(3600L);

        var response = authService.register(new RegisterRequest("Agent@Example.com", "securepass"));

        assertEquals("agent@example.com", response.user().email());
        assertEquals("signed-token", response.accessToken());
    }

    @Test
    void loginRejectsIncorrectPassword() {
        AppUser user = new AppUser();
        user.setPasswordHash("hashed-password");
        when(userRepository.findByEmailIgnoreCase("agent@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong-password", "hashed-password")).thenReturn(false);

        assertThrows(ResponseStatusException.class, () -> authService.login(new LoginRequest("agent@example.com", "wrong-password")));
    }
}
