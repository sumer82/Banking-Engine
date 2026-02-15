package com.bank.positionservice.kafka;

import com.bank.positionservice.dto.UserEvent;
import com.bank.positionservice.entity.Account;
import com.bank.positionservice.service.AccountService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserConsumer {

    private final AccountService accountService; // Your DB repository for positions

    @KafkaListener(topics = "user-created-topic", groupId = "position-service-group")
    public void consumeUserCreated(UserEvent event) {
        log.info("Received UserCreatedEvent for ID: {}. Initializing wallet...", event.getUserId());

        // Logic to create the wallet
        Account account = new Account();
        account.setUserId(event.getUserId());
        account.setBalance(BigDecimal.ZERO);
        account.setCurrancy("INR");
        account.setStatus("ACTIVE");

        accountService.create(account);
        log.info("Wallet successfully created for User ID: {}", event.getUserId());
    }
}