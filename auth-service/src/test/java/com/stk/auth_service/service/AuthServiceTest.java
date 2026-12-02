package com.stk.auth_service.service;

import com.stk.auth_service.dto.LoginRequest;
import com.stk.auth_service.dto.RegisterRequest;
import com.stk.auth_service.mapper.UserMapper;
import com.stk.auth_service.model.User;
import com.stk.auth_service.repository.UserRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuthServiceTest {
    private final UserRepository users = mock(UserRepository.class);
    private final PasswordEncoder passwords = mock(PasswordEncoder.class);
    private final AuthService auth = new AuthService(users, mock(UserMapper.class), passwords,
            mock(JwtEncoder.class), "test", "helpdesk", 3600);

    @Test
    void registerNormalizesTheAccountAndHashesThePassword() {
        when(passwords.encode("securepass")).thenReturn("encoded");
        auth.register(new RegisterRequest("Agent", "Agent@Example.com", "securepass"));
        var captor = ArgumentCaptor.forClass(User.class);
        verify(users).saveAndFlush(captor.capture());
        assertEquals("agent", captor.getValue().getUsername());
        assertEquals("agent@example.com", captor.getValue().getEmail());
        assertEquals("encoded", captor.getValue().getPassword());
    }

    @Test
    void loginRejectsIncorrectPassword() {
        User user = new User();
        user.setPassword("encoded");
        when(users.findByUsernameIgnoreCase("agent")).thenReturn(Optional.of(user));
        assertThrows(ResponseStatusException.class, () -> auth.login(new LoginRequest("agent", "incorrect")));
        verify(passwords).matches("incorrect", "encoded");
    }
}
