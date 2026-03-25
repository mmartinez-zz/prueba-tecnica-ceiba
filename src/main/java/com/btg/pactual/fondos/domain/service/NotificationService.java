package com.btg.pactual.fondos.domain.service;

import com.btg.pactual.fondos.domain.model.Client;
import com.btg.pactual.fondos.domain.model.Fund;
import com.btg.pactual.fondos.domain.model.NotificationPreference;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {
    
    @Value("${app.notification.enabled:true}")
    private boolean notificationEnabled;
    
    public void sendSubscriptionNotification(Client client, Fund fund, BigDecimal amount) {
        if (!notificationEnabled) {
            log.info("Notifications are disabled");
            return;
        }
        
        String message = buildSubscriptionMessage(client, fund, amount);
        
        if (client.getNotificationPreference() == NotificationPreference.EMAIL) {
            sendEmail(client.getEmail(), "Suscripción a Fondo Exitosa", message);
        } else if (client.getNotificationPreference() == NotificationPreference.SMS) {
            sendSMS(client.getPhone(), message);
        }
    }
    
    private String buildSubscriptionMessage(Client client, Fund fund, BigDecimal amount) {
        return String.format(
            "Estimado/a %s %s,\n\n" +
            "Su suscripción al fondo %s ha sido exitosa.\n" +
            "Monto invertido: COP $%s\n\n" +
            "Gracias por confiar en BTG Pactual.",
            client.getFirstName(),
            client.getLastName(),
            fund.getName(),
            amount
        );
    }
    
    private void sendEmail(String to, String subject, String message) {
        log.info("Sending email to: {}", to);
        log.info("Subject: {}", subject);
        log.info("Message: {}", message);
    }
    
    private void sendSMS(String phone, String message) {
        log.info("Sending SMS to: {}", phone);
        log.info("Message: {}", message);
    }
}
