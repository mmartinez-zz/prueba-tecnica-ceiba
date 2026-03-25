package com.btg.pactual.fondos.domain.service;

import com.btg.pactual.fondos.application.dto.CancellationRequest;
import com.btg.pactual.fondos.application.dto.SubscriptionRequest;
import com.btg.pactual.fondos.application.dto.TransactionResponse;
import com.btg.pactual.fondos.domain.model.*;
import com.btg.pactual.fondos.infrastructure.exception.BusinessException;
import com.btg.pactual.fondos.infrastructure.exception.DuplicateSubscriptionException;
import com.btg.pactual.fondos.infrastructure.exception.InsufficientBalanceException;
import com.btg.pactual.fondos.infrastructure.exception.ResourceNotFoundException;
import com.btg.pactual.fondos.infrastructure.repository.ClientRepository;
import com.btg.pactual.fondos.infrastructure.repository.FundRepository;
import com.btg.pactual.fondos.infrastructure.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class FundService {
    
    private final FundRepository fundRepository;
    private final ClientRepository clientRepository;
    private final TransactionRepository transactionRepository;
    private final NotificationService notificationService;
    
    public TransactionResponse subscribe(String clientId, SubscriptionRequest request) {
        log.info("Processing subscription for client {} to fund {}", clientId, request.getFundId());
        
        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new ResourceNotFoundException("Client not found"));
        
        Fund fund = fundRepository.findById(request.getFundId())
                .orElseThrow(() -> new ResourceNotFoundException("Fund not found"));
        
        if (client.hasSubscription(fund.getId())) {
            throw new DuplicateSubscriptionException(fund.getName());
        }
        
        BigDecimal subscriptionAmount = request.getAmount();
        
        if (subscriptionAmount.compareTo(fund.getMinimumAmount()) < 0) {
            throw new BusinessException(
                String.format("El monto mínimo para el fondo %s es COP $%s", 
                    fund.getName(), fund.getMinimumAmount())
            );
        }
        
        if (client.getBalance().compareTo(subscriptionAmount) < 0) {
            throw new InsufficientBalanceException(fund.getName());
        }
        
        client.setBalance(client.getBalance().subtract(subscriptionAmount));
        
        Subscription subscription = Subscription.builder()
                .fundId(fund.getId())
                .amount(subscriptionAmount)
                .subscribedAt(LocalDateTime.now())
                .build();
        
        client.addSubscription(subscription);
        clientRepository.save(client);
        
        Transaction transaction = Transaction.builder()
                .clientId(clientId)
                .fundId(fund.getId())
                .fundName(fund.getName())
                .type(TransactionType.SUBSCRIPTION)
                .amount(subscriptionAmount)
                .timestamp(LocalDateTime.now())
                .build();
        
        transaction = transactionRepository.save(transaction);
        
        notificationService.sendSubscriptionNotification(client, fund, subscriptionAmount);
        
        log.info("Subscription completed successfully. Transaction ID: {}", transaction.getId());
        
        return mapToTransactionResponse(transaction);
    }
    
    public TransactionResponse cancel(String clientId, CancellationRequest request) {
        log.info("Processing cancellation for client {} from fund {}", clientId, request.getFundId());
        
        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new ResourceNotFoundException("Client not found"));
        
        Fund fund = fundRepository.findById(request.getFundId())
                .orElseThrow(() -> new ResourceNotFoundException("Fund not found"));
        
        if (!client.hasSubscription(fund.getId())) {
            throw new BusinessException(
                String.format("No está suscrito al fondo %s", fund.getName())
            );
        }
        
        Subscription subscription = client.getSubscriptions().stream()
                .filter(sub -> sub.getFundId().equals(fund.getId()))
                .findFirst()
                .orElseThrow(() -> new BusinessException("Subscription not found"));
        
        BigDecimal refundAmount = subscription.getAmount();
        client.setBalance(client.getBalance().add(refundAmount));
        client.removeSubscription(fund.getId());
        clientRepository.save(client);
        
        Transaction transaction = Transaction.builder()
                .clientId(clientId)
                .fundId(fund.getId())
                .fundName(fund.getName())
                .type(TransactionType.CANCELLATION)
                .amount(refundAmount)
                .timestamp(LocalDateTime.now())
                .build();
        
        transaction = transactionRepository.save(transaction);
        
        log.info("Cancellation completed successfully. Transaction ID: {}", transaction.getId());
        
        return mapToTransactionResponse(transaction);
    }
    
    public List<TransactionResponse> getTransactionHistory(String clientId) {
        log.info("Retrieving transaction history for client {}", clientId);
        
        clientRepository.findById(clientId)
                .orElseThrow(() -> new ResourceNotFoundException("Client not found"));
        
        return transactionRepository.findByClientId(clientId).stream()
                .map(this::mapToTransactionResponse)
                .collect(Collectors.toList());
    }
    
    public List<Fund> getAllFunds() {
        return fundRepository.findAll();
    }
    
    public Fund getFundById(Long id) {
        return fundRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Fund not found"));
    }
    
    private TransactionResponse mapToTransactionResponse(Transaction transaction) {
        return TransactionResponse.builder()
                .id(transaction.getId())
                .clientId(transaction.getClientId())
                .fundId(transaction.getFundId())
                .fundName(transaction.getFundName())
                .type(transaction.getType())
                .amount(transaction.getAmount())
                .timestamp(transaction.getTimestamp())
                .build();
    }
}
