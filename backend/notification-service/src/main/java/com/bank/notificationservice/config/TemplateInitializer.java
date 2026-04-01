package com.bank.notificationservice.config;

import com.bank.notificationservice.entity.NotificationTemplate;
import com.bank.notificationservice.repository.TemplateRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class TemplateInitializer {

    private final TemplateRepository templateRepository;

    @PostConstruct
    public void init() {
        if (!templateRepository.existsById("TRANSACTION_DEBIT")) {
            NotificationTemplate debitTemplate = new NotificationTemplate();
            debitTemplate.setId("TRANSACTION_DEBIT");
            debitTemplate.setContent("Your account has been debited with {{amount}} for {{type}} to {{target}}.");
            debitTemplate.setDescription("Template for debit transactions");
            templateRepository.save(debitTemplate);
        }

        if (!templateRepository.existsById("TRANSACTION_CREDIT")) {
            NotificationTemplate creditTemplate = new NotificationTemplate();
            creditTemplate.setId("TRANSACTION_CREDIT");
            creditTemplate.setContent("Your account has been credited with {{amount}} for {{type}} from {{source}}.");
            creditTemplate.setDescription("Template for credit transactions");
            templateRepository.save(creditTemplate);
        }
    }
}
