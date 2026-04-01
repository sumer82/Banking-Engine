package com.bank.notificationservice.service;

import com.bank.notificationservice.dto.AuditLogEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class AuditConsumerService {

    @KafkaListener(topics = "transaction-audit-topic", groupId = "audit-reconciliation-group")
    public void consumeAuditLog(AuditLogEvent event) {
        log.info("[AUDIT-PIPELINE] Received Audit Event for Transaction ID: {}", event.getTransactionId());
        log.info("[AUDIT-PIPELINE] Sender: {}, Receiver: {}, Amount: {}, Type: {}", 
                event.getSenderAccount(), event.getReceiverAccount(), event.getAmount(), event.getType());
        
        // Mock Real-time Reconciliation / Fraud Detection logic
        if (event.getAmount().doubleValue() > 10000) {
            log.warn("[FRAUD-DETECTION] High-value transaction detected! Transaction ID: {}. Flagging for review.", event.getTransactionId());
        } else {
            log.info("[RECONCILIATION] Transaction {} verified and reconciled.", event.getTransactionId());
        }
    }
}
