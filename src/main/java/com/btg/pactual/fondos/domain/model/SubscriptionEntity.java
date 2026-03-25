package com.btg.pactual.fondos.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbAttribute;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@DynamoDbBean
public class SubscriptionEntity {
    
    @DynamoDbAttribute("fundId")
    private Long fundId;
    
    @DynamoDbAttribute("amount")
    private String amount;
    
    @DynamoDbAttribute("subscribedAt")
    private String subscribedAt;
    
    public Subscription toSubscription() {
        return Subscription.builder()
                .fundId(fundId)
                .amount(new BigDecimal(amount))
                .subscribedAt(LocalDateTime.parse(subscribedAt))
                .build();
    }
    
    public static SubscriptionEntity fromSubscription(Subscription subscription) {
        return SubscriptionEntity.builder()
                .fundId(subscription.getFundId())
                .amount(subscription.getAmount().toString())
                .subscribedAt(subscription.getSubscribedAt().toString())
                .build();
    }
}
