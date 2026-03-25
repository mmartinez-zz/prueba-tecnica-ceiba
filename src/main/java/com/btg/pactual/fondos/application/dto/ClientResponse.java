package com.btg.pactual.fondos.application.dto;

import com.btg.pactual.fondos.domain.model.NotificationPreference;
import com.btg.pactual.fondos.domain.model.Subscription;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClientResponse {
    private String id;
    private String email;
    private String firstName;
    private String lastName;
    private String phone;
    private BigDecimal balance;
    private NotificationPreference notificationPreference;
    private List<Subscription> subscriptions;
}
