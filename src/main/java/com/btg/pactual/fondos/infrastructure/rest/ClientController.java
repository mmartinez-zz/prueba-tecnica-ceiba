package com.btg.pactual.fondos.infrastructure.rest;

import com.btg.pactual.fondos.application.dto.ClientResponse;
import com.btg.pactual.fondos.domain.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/clients")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearer-jwt")
@Tag(name = "Clients", description = "Client profile endpoints")
public class ClientController {
    
    private final AuthService authService;
    
    @GetMapping("/profile")
    @Operation(summary = "Get authenticated client profile")
    public ResponseEntity<ClientResponse> getProfile(Authentication authentication) {
        String clientId = (String) authentication.getPrincipal();
        ClientResponse response = authService.getClientProfile(clientId);
        return ResponseEntity.ok(response);
    }
}
