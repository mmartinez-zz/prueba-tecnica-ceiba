package com.btg.pactual.fondos.domain.service;

import com.btg.pactual.fondos.application.dto.AuthRequest;
import com.btg.pactual.fondos.application.dto.AuthResponse;
import com.btg.pactual.fondos.application.dto.ClientResponse;
import com.btg.pactual.fondos.application.dto.RegisterRequest;
import com.btg.pactual.fondos.domain.model.Client;
import com.btg.pactual.fondos.infrastructure.exception.BusinessException;
import com.btg.pactual.fondos.infrastructure.exception.ResourceNotFoundException;
import com.btg.pactual.fondos.infrastructure.repository.ClientRepository;
import com.btg.pactual.fondos.infrastructure.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {
    
    private final ClientRepository clientRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    
    @Value("${app.client.initial-balance:500000}")
    private BigDecimal initialBalance;
    
    public AuthResponse register(RegisterRequest request) {
        log.info("Registering new client: {}", request.getEmail());
        
        if (clientRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException("Email already registered");
        }
        
        List<String> roles = new ArrayList<>();
        roles.add("ROLE_USER");
        
        Client client = Client.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .phone(request.getPhone())
                .balance(initialBalance)
                .notificationPreference(request.getNotificationPreference())
                .roles(roles)
                .subscriptions(new ArrayList<>())
                .build();
        
        client = clientRepository.save(client);
        
        String token = jwtTokenProvider.generateToken(client.getEmail(), client.getRoles());
        
        log.info("Client registered successfully: {}", client.getId());
        
        return AuthResponse.builder()
                .token(token)
                .type("Bearer")
                .email(client.getEmail())
                .firstName(client.getFirstName())
                .lastName(client.getLastName())
                .build();
    }
    
    public AuthResponse login(AuthRequest request) {
        log.info("Login attempt for: {}", request.getEmail());
        
        Client client = clientRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BadCredentialsException("Invalid credentials"));
        
        if (!passwordEncoder.matches(request.getPassword(), client.getPassword())) {
            throw new BadCredentialsException("Invalid credentials");
        }
        
        String token = jwtTokenProvider.generateToken(client.getEmail(), client.getRoles());
        
        log.info("Login successful for: {}", client.getEmail());
        
        return AuthResponse.builder()
                .token(token)
                .type("Bearer")
                .email(client.getEmail())
                .firstName(client.getFirstName())
                .lastName(client.getLastName())
                .build();
    }
    
    public ClientResponse getClientProfile(String clientId) {
        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new ResourceNotFoundException("Client not found"));
        
        return ClientResponse.builder()
                .id(client.getId())
                .email(client.getEmail())
                .firstName(client.getFirstName())
                .lastName(client.getLastName())
                .phone(client.getPhone())
                .balance(client.getBalance())
                .notificationPreference(client.getNotificationPreference())
                .subscriptions(client.getSubscriptions())
                .build();
    }
}
