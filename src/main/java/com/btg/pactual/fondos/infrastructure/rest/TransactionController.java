package com.btg.pactual.fondos.infrastructure.rest;

import com.btg.pactual.fondos.application.dto.TransactionResponse;
import com.btg.pactual.fondos.domain.service.FundService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/transactions")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearer-jwt")
@Tag(name = "Transactions", description = "Transaction history endpoints")
public class TransactionController {
    
    private final FundService fundService;
    
    @GetMapping("/history")
    @Operation(summary = "Get transaction history for authenticated client")
    public ResponseEntity<List<TransactionResponse>> getTransactionHistory(Authentication authentication) {
        String clientId = (String) authentication.getPrincipal();
        List<TransactionResponse> transactions = fundService.getTransactionHistory(clientId);
        return ResponseEntity.ok(transactions);
    }
}
