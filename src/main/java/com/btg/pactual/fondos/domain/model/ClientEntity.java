package com.btg.pactual.fondos.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@DynamoDbBean
public class ClientEntity {
    
    @DynamoDbPartitionKey
    @DynamoDbAttribute("id")
    private String id;
    
    @DynamoDbAttribute("email")
    private String email;
    
    @DynamoDbAttribute("password")
    private String password;
    
    @DynamoDbAttribute("firstName")
    private String firstName;
    
    @DynamoDbAttribute("lastName")
    private String lastName;
    
    @DynamoDbAttribute("phone")
    private String phone;
    
    @DynamoDbAttribute("balance")
    private String balance;
    
    @DynamoDbAttribute("notificationPreference")
    private String notificationPreference;
    
    @DynamoDbAttribute("roles")
    private List<String> roles;
    
    @DynamoDbAttribute("subscriptions")
    private List<SubscriptionEntity> subscriptions;
    
    public Client toClient() {
        List<Subscription> subs = new ArrayList<>();
        if (subscriptions != null) {
            subscriptions.forEach(se -> subs.add(se.toSubscription()));
        }
        
        return Client.builder()
                .id(id)
                .email(email)
                .password(password)
                .firstName(firstName)
                .lastName(lastName)
                .phone(phone)
                .balance(new BigDecimal(balance))
                .notificationPreference(NotificationPreference.valueOf(notificationPreference))
                .roles(roles)
                .subscriptions(subs)
                .build();
    }
    
    public static ClientEntity fromClient(Client client) {
        List<SubscriptionEntity> subEntities = new ArrayList<>();
        if (client.getSubscriptions() != null) {
            client.getSubscriptions().forEach(s -> subEntities.add(SubscriptionEntity.fromSubscription(s)));
        }
        
        return ClientEntity.builder()
                .id(client.getId())
                .email(client.getEmail())
                .password(client.getPassword())
                .firstName(client.getFirstName())
                .lastName(client.getLastName())
                .phone(client.getPhone())
                .balance(client.getBalance().toString())
                .notificationPreference(client.getNotificationPreference().name())
                .roles(client.getRoles())
                .subscriptions(subEntities)
                .build();
    }
}
