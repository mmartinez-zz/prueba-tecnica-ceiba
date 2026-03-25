package com.btg.pactual.fondos.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@DynamoDbBean
public class TransactionEntity {
    
    @DynamoDbPartitionKey
    @DynamoDbAttribute("id")
    private String id;
    
    @DynamoDbSecondaryPartitionKey(indexNames = "clientId-index")
    @DynamoDbAttribute("clientId")
    private String clientId;
    
    @DynamoDbAttribute("fundId")
    private Long fundId;
    
    @DynamoDbAttribute("fundName")
    private String fundName;
    
    @DynamoDbAttribute("type")
    private String type;
    
    @DynamoDbAttribute("amount")
    private String amount;
    
    @DynamoDbSecondarySortKey(indexNames = "clientId-index")
    @DynamoDbAttribute("timestamp")
    private String timestamp;
    
    public Transaction toTransaction() {
        return Transaction.builder()
                .id(id)
                .clientId(clientId)
                .fundId(fundId)
                .fundName(fundName)
                .type(TransactionType.valueOf(type))
                .amount(new BigDecimal(amount))
                .timestamp(LocalDateTime.parse(timestamp))
                .build();
    }
    
    public static TransactionEntity fromTransaction(Transaction transaction) {
        return TransactionEntity.builder()
                .id(transaction.getId())
                .clientId(transaction.getClientId())
                .fundId(transaction.getFundId())
                .fundName(transaction.getFundName())
                .type(transaction.getType().name())
                .amount(transaction.getAmount().toString())
                .timestamp(transaction.getTimestamp().toString())
                .build();
    }
}
