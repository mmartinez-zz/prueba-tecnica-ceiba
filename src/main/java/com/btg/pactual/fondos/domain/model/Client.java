package com.btg.pactual.fondos.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Client {
    private String id;
    private String email;
    private String password;
    private String firstName;
    private String lastName;
    private String phone;
    private BigDecimal balance;
    private NotificationPreference notificationPreference;
    private List<String> roles;
    
    @Builder.Default
    private List<Subscription> subscriptions = new ArrayList<>();
    
    public void addSubscription(Subscription subscription) {
        if (this.subscriptions == null) {
            this.subscriptions = new ArrayList<>();
        }
        this.subscriptions.add(subscription);
    }
    
    public void removeSubscription(Long fundId) {
        if (this.subscriptions != null) {
            this.subscriptions.removeIf(sub -> sub.getFundId().equals(fundId));
        }
    }
    
    public boolean hasSubscription(Long fundId) {
        return this.subscriptions != null && 
               this.subscriptions.stream().anyMatch(sub -> sub.getFundId().equals(fundId));
    }
}
