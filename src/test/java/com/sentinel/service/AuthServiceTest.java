package com.sentinel.service;

import com.sentinel.dto.AuthResponse;
import com.sentinel.dto.RegisterRequest;
import com.sentinel.entity.NotificationPreference;
import com.sentinel.entity.User;
import com.sentinel.entity.enums.Role;
import com.sentinel.exception.DuplicateResourceException;
import com.sentinel.repository.NotificationPreferenceRepository;
import com.sentinel.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.SecurityContextRepository;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private NotificationPreferenceRepository preferenceRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private SecurityContextRepository securityContextRepository;

    @InjectMocks
    private AuthService authService;

    private RegisterRequest sampleRegisterRequest;

    @BeforeEach
    void setUp() {
        sampleRegisterRequest = new RegisterRequest(
                "alexdev",
                "alex@example.com",
                "Secret123!",
                "Alex Hunter",
                Role.ROLE_USER
        );
    }

    @Test
    @DisplayName("Should successfully register a new user and create default notification preferences")
    void register_Success() {
        when(userRepository.existsByUsername("alexdev")).thenReturn(false);
        when(userRepository.existsByEmail("alex@example.com")).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("$2a$10$encodedPasswordHash");

        User savedUser = new User("alexdev", "alex@example.com", "$2a$10$encodedPasswordHash", "Alex Hunter", Role.ROLE_USER);
        savedUser.setId(1L);
        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        AuthResponse response = authService.register(sampleRegisterRequest);

        assertNotNull(response);
        assertTrue(response.isSuccess());
        assertEquals("alexdev", response.getUsername());
        assertEquals("alex@example.com", response.getEmail());
        assertEquals(1L, response.getUserId());

        // Verify password was hashed using BCrypt
        verify(passwordEncoder).encode("Secret123!");
        // Verify user was persisted
        verify(userRepository).save(any(User.class));
        // Verify default notification preferences were persisted
        verify(preferenceRepository).save(any(NotificationPreference.class));
    }

    @Test
    @DisplayName("Should throw DuplicateResourceException when username is already taken")
    void register_DuplicateUsername_ThrowsException() {
        when(userRepository.existsByUsername("alexdev")).thenReturn(true);

        DuplicateResourceException exception = assertThrows(
                DuplicateResourceException.class,
                () -> authService.register(sampleRegisterRequest)
        );

        assertTrue(exception.getMessage().contains("Username 'alexdev' is already taken"));
        verify(userRepository, never()).save(any());
        verify(preferenceRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw DuplicateResourceException when email is already registered")
    void register_DuplicateEmail_ThrowsException() {
        when(userRepository.existsByUsername("alexdev")).thenReturn(false);
        when(userRepository.existsByEmail("alex@example.com")).thenReturn(true);

        DuplicateResourceException exception = assertThrows(
                DuplicateResourceException.class,
                () -> authService.register(sampleRegisterRequest)
        );

        assertTrue(exception.getMessage().contains("Email 'alex@example.com' is already registered"));
        verify(userRepository, never()).save(any());
        verify(preferenceRepository, never()).save(any());
    }
}

