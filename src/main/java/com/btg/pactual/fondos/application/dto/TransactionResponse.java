package com.btg.pactual.fondos.application.dto;

import com.btg.pactual.fondos.domain.model.TransactionType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransactionResponse {
    private String id;
    private String clientId;
    private Long fundId;
    private String fundName;
    private TransactionType type;
    private BigDecimal amount;
    private LocalDateTime timestamp;
}
