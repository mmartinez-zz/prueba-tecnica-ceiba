package com.btg.pactual.fondos.infrastructure.rest;

import com.btg.pactual.fondos.application.dto.CancellationRequest;
import com.btg.pactual.fondos.application.dto.FundResponse;
import com.btg.pactual.fondos.application.dto.SubscriptionRequest;
import com.btg.pactual.fondos.application.dto.TransactionResponse;
import com.btg.pactual.fondos.domain.model.Fund;
import com.btg.pactual.fondos.domain.service.FundService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/funds")
@RequiredArgsConstructor
@Tag(name = "Funds", description = "Fund management endpoints")
public class FundController {
    
    private final FundService fundService;
    
    @GetMapping("/list")
    @Operation(summary = "Get all available funds")
    public ResponseEntity<List<FundResponse>> getAllFunds() {
        List<Fund> funds = fundService.getAllFunds();
        List<FundResponse> response = funds.stream()
                .map(this::mapToFundResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Get fund by ID")
    public ResponseEntity<FundResponse> getFundById(@PathVariable Long id) {
        Fund fund = fundService.getFundById(id);
        return ResponseEntity.ok(mapToFundResponse(fund));
    }
    
    @PostMapping("/subscribe")
    @SecurityRequirement(name = "bearer-jwt")
    @Operation(summary = "Subscribe to a fund")
    public ResponseEntity<TransactionResponse> subscribe(
            @Valid @RequestBody SubscriptionRequest request,
            Authentication authentication) {
        
        String clientId = (String) authentication.getPrincipal();
        TransactionResponse response = fundService.subscribe(clientId, request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }
    
    @PostMapping("/cancel")
    @SecurityRequirement(name = "bearer-jwt")
    @Operation(summary = "Cancel fund subscription")
    public ResponseEntity<TransactionResponse> cancel(
            @Valid @RequestBody CancellationRequest request,
            Authentication authentication) {
        
        String clientId = (String) authentication.getPrincipal();
        TransactionResponse response = fundService.cancel(clientId, request);
        return ResponseEntity.ok(response);
    }
    
    private FundResponse mapToFundResponse(Fund fund) {
        return FundResponse.builder()
                .id(fund.getId())
                .name(fund.getName())
                .minimumAmount(fund.getMinimumAmount())
                .category(fund.getCategory())
                .build();
    }
}
