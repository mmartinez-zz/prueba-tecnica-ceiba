package com.btg.pactual.fondos.domain.service;

import com.btg.pactual.fondos.application.dto.AuthRequest;
import com.btg.pactual.fondos.application.dto.AuthResponse;
import com.btg.pactual.fondos.application.dto.ClientResponse;
import com.btg.pactual.fondos.application.dto.RegisterRequest;
import com.btg.pactual.fondos.domain.model.Client;
import com.btg.pactual.fondos.domain.model.NotificationPreference;
import com.btg.pactual.fondos.infrastructure.exception.BusinessException;
import com.btg.pactual.fondos.infrastructure.exception.ResourceNotFoundException;
import com.btg.pactual.fondos.infrastructure.repository.ClientRepository;
import com.btg.pactual.fondos.infrastructure.security.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private ClientRepository clientRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtTokenProvider jwtTokenProvider;

    @InjectMocks
    private AuthService authService;

    private RegisterRequest registerRequest;
    private Client testClient;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(authService, "initialBalance", new BigDecimal("500000"));

        registerRequest = RegisterRequest.builder()
                .email("test@example.com")
                .password("password123")
                .firstName("John")
                .lastName("Doe")
                .phone("1234567890")
                .notificationPreference(NotificationPreference.EMAIL)
                .build();

        List<String> roles = new ArrayList<>();
        roles.add("ROLE_USER");

        testClient = Client.builder()
                .id("client-123")
                .email("test@example.com")
                .password("encodedPassword")
                .firstName("John")
                .lastName("Doe")
                .phone("1234567890")
                .balance(new BigDecimal("500000"))
                .notificationPreference(NotificationPreference.EMAIL)
                .roles(roles)
                .subscriptions(new ArrayList<>())
                .build();
    }

    @Test
    void register_Success() {
        when(clientRepository.existsByEmail(registerRequest.getEmail())).thenReturn(false);
        when(passwordEncoder.encode(registerRequest.getPassword())).thenReturn("encodedPassword");
        when(clientRepository.save(any(Client.class))).thenReturn(testClient);
        when(jwtTokenProvider.generateToken(anyString(), anyList())).thenReturn("jwt-token");

        AuthResponse response = authService.register(registerRequest);

        assertNotNull(response);
        assertEquals("jwt-token", response.getToken());
        assertEquals("Bearer", response.getType());
        assertEquals("test@example.com", response.getEmail());
        assertEquals("John", response.getFirstName());
        
        verify(clientRepository).save(any(Client.class));
    }

    @Test
    void register_EmailAlreadyExists_ThrowsException() {
        when(clientRepository.existsByEmail(registerRequest.getEmail())).thenReturn(true);

        assertThrows(BusinessException.class, () -> {
            authService.register(registerRequest);
        });

        verify(clientRepository, never()).save(any());
    }

    @Test
    void login_Success() {
        AuthRequest authRequest = AuthRequest.builder()
                .email("test@example.com")
                .password("password123")
                .build();

        when(clientRepository.findByEmail(authRequest.getEmail())).thenReturn(Optional.of(testClient));
        when(passwordEncoder.matches(authRequest.getPassword(), testClient.getPassword())).thenReturn(true);
        when(jwtTokenProvider.generateToken(anyString(), anyList())).thenReturn("jwt-token");

        AuthResponse response = authService.login(authRequest);

        assertNotNull(response);
        assertEquals("jwt-token", response.getToken());
        assertEquals("Bearer", response.getType());
    }

    @Test
    void login_InvalidEmail_ThrowsException() {
        AuthRequest authRequest = AuthRequest.builder()
                .email("wrong@example.com")
                .password("password123")
                .build();

        when(clientRepository.findByEmail(authRequest.getEmail())).thenReturn(Optional.empty());

        assertThrows(BadCredentialsException.class, () -> {
            authService.login(authRequest);
        });
    }

    @Test
    void login_InvalidPassword_ThrowsException() {
        AuthRequest authRequest = AuthRequest.builder()
                .email("test@example.com")
                .password("wrongpassword")
                .build();

        when(clientRepository.findByEmail(authRequest.getEmail())).thenReturn(Optional.of(testClient));
        when(passwordEncoder.matches(authRequest.getPassword(), testClient.getPassword())).thenReturn(false);

        assertThrows(BadCredentialsException.class, () -> {
            authService.login(authRequest);
        });
    }

    @Test
    void getClientProfile_Success() {
        when(clientRepository.findById("client-123")).thenReturn(Optional.of(testClient));

        ClientResponse response = authService.getClientProfile("client-123");

        assertNotNull(response);
        assertEquals("client-123", response.getId());
        assertEquals("test@example.com", response.getEmail());
        assertEquals("John", response.getFirstName());
    }

    @Test
    void getClientProfile_NotFound_ThrowsException() {
        when(clientRepository.findById("client-123")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            authService.getClientProfile("client-123");
        });
    }
}
