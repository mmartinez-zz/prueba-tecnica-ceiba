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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FundServiceTest {

    @Mock
    private FundRepository fundRepository;

    @Mock
    private ClientRepository clientRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private FundService fundService;

    private Client testClient;
    private Fund testFund;

    @BeforeEach
    void setUp() {
        testClient = Client.builder()
                .id("client-123")
                .email("test@example.com")
                .firstName("John")
                .lastName("Doe")
                .balance(new BigDecimal("500000"))
                .notificationPreference(NotificationPreference.EMAIL)
                .subscriptions(new ArrayList<>())
                .build();

        testFund = Fund.builder()
                .id(1L)
                .name("FPV_BTG_PACTUAL_RECAUDADORA")
                .minimumAmount(new BigDecimal("75000"))
                .category(FundCategory.FPV)
                .build();
    }

    @Test
    void subscribe_Success() {
        SubscriptionRequest request = SubscriptionRequest.builder()
                .fundId(1L)
                .amount(new BigDecimal("100000"))
                .build();

        Transaction savedTransaction = Transaction.builder()
                .id("tx-123")
                .clientId("client-123")
                .fundId(1L)
                .fundName(testFund.getName())
                .type(TransactionType.SUBSCRIPTION)
                .amount(new BigDecimal("100000"))
                .timestamp(LocalDateTime.now())
                .build();

        when(clientRepository.findById("client-123")).thenReturn(Optional.of(testClient));
        when(fundRepository.findById(1L)).thenReturn(Optional.of(testFund));
        when(transactionRepository.save(any(Transaction.class))).thenReturn(savedTransaction);

        TransactionResponse response = fundService.subscribe("client-123", request);

        assertNotNull(response);
        assertEquals("tx-123", response.getId());
        assertEquals(TransactionType.SUBSCRIPTION, response.getType());
        assertEquals(new BigDecimal("100000"), response.getAmount());
        
        verify(clientRepository).save(testClient);
        verify(notificationService).sendSubscriptionNotification(eq(testClient), eq(testFund), any(BigDecimal.class));
    }

    @Test
    void subscribe_InsufficientBalance_ThrowsException() {
        SubscriptionRequest request = SubscriptionRequest.builder()
                .fundId(1L)
                .amount(new BigDecimal("600000"))
                .build();

        when(clientRepository.findById("client-123")).thenReturn(Optional.of(testClient));
        when(fundRepository.findById(1L)).thenReturn(Optional.of(testFund));

        assertThrows(InsufficientBalanceException.class, () -> {
            fundService.subscribe("client-123", request);
        });

        verify(transactionRepository, never()).save(any());
    }

    @Test
    void subscribe_BelowMinimumAmount_ThrowsException() {
        SubscriptionRequest request = SubscriptionRequest.builder()
                .fundId(1L)
                .amount(new BigDecimal("50000"))
                .build();

        when(clientRepository.findById("client-123")).thenReturn(Optional.of(testClient));
        when(fundRepository.findById(1L)).thenReturn(Optional.of(testFund));

        assertThrows(BusinessException.class, () -> {
            fundService.subscribe("client-123", request);
        });
    }

    @Test
    void subscribe_DuplicateSubscription_ThrowsException() {
        Subscription existingSubscription = Subscription.builder()
                .fundId(1L)
                .amount(new BigDecimal("100000"))
                .subscribedAt(LocalDateTime.now())
                .build();
        testClient.addSubscription(existingSubscription);

        SubscriptionRequest request = SubscriptionRequest.builder()
                .fundId(1L)
                .amount(new BigDecimal("100000"))
                .build();

        when(clientRepository.findById("client-123")).thenReturn(Optional.of(testClient));
        when(fundRepository.findById(1L)).thenReturn(Optional.of(testFund));

        assertThrows(DuplicateSubscriptionException.class, () -> {
            fundService.subscribe("client-123", request);
        });
    }

    @Test
    void subscribe_ClientNotFound_ThrowsException() {
        SubscriptionRequest request = SubscriptionRequest.builder()
                .fundId(1L)
                .amount(new BigDecimal("100000"))
                .build();

        when(clientRepository.findById("client-123")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            fundService.subscribe("client-123", request);
        });
    }

    @Test
    void cancel_Success() {
        Subscription subscription = Subscription.builder()
                .fundId(1L)
                .amount(new BigDecimal("100000"))
                .subscribedAt(LocalDateTime.now())
                .build();
        testClient.addSubscription(subscription);
        testClient.setBalance(new BigDecimal("400000"));

        CancellationRequest request = CancellationRequest.builder()
                .fundId(1L)
                .build();

        Transaction savedTransaction = Transaction.builder()
                .id("tx-456")
                .clientId("client-123")
                .fundId(1L)
                .fundName(testFund.getName())
                .type(TransactionType.CANCELLATION)
                .amount(new BigDecimal("100000"))
                .timestamp(LocalDateTime.now())
                .build();

        when(clientRepository.findById("client-123")).thenReturn(Optional.of(testClient));
        when(fundRepository.findById(1L)).thenReturn(Optional.of(testFund));
        when(transactionRepository.save(any(Transaction.class))).thenReturn(savedTransaction);

        TransactionResponse response = fundService.cancel("client-123", request);

        assertNotNull(response);
        assertEquals("tx-456", response.getId());
        assertEquals(TransactionType.CANCELLATION, response.getType());
        assertEquals(new BigDecimal("500000"), testClient.getBalance());
        
        verify(clientRepository).save(testClient);
    }

    @Test
    void cancel_NoSubscription_ThrowsException() {
        CancellationRequest request = CancellationRequest.builder()
                .fundId(1L)
                .build();

        when(clientRepository.findById("client-123")).thenReturn(Optional.of(testClient));
        when(fundRepository.findById(1L)).thenReturn(Optional.of(testFund));

        assertThrows(BusinessException.class, () -> {
            fundService.cancel("client-123", request);
        });
    }

    @Test
    void getTransactionHistory_Success() {
        List<Transaction> transactions = new ArrayList<>();
        transactions.add(Transaction.builder()
                .id("tx-1")
                .clientId("client-123")
                .fundId(1L)
                .fundName("Fund 1")
                .type(TransactionType.SUBSCRIPTION)
                .amount(new BigDecimal("100000"))
                .timestamp(LocalDateTime.now())
                .build());

        when(clientRepository.findById("client-123")).thenReturn(Optional.of(testClient));
        when(transactionRepository.findByClientId("client-123")).thenReturn(transactions);

        List<TransactionResponse> result = fundService.getTransactionHistory("client-123");

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("tx-1", result.get(0).getId());
    }

    @Test
    void getAllFunds_Success() {
        List<Fund> funds = new ArrayList<>();
        funds.add(testFund);

        when(fundRepository.findAll()).thenReturn(funds);

        List<Fund> result = fundService.getAllFunds();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(testFund.getId(), result.get(0).getId());
    }

    @Test
    void getFundById_Success() {
        when(fundRepository.findById(1L)).thenReturn(Optional.of(testFund));

        Fund result = fundService.getFundById(1L);

        assertNotNull(result);
        assertEquals(testFund.getId(), result.getId());
    }

    @Test
    void getFundById_NotFound_ThrowsException() {
        when(fundRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            fundService.getFundById(1L);
        });
    }
}
