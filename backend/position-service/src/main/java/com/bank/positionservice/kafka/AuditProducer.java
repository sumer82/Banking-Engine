package com.bank.positionservice.kafka;

import com.bank.positionservice.entity.AuditLog;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class AuditProducer {
    private static final String TOPIC = "transaction-audit-topic";
    private final KafkaTemplate<String, AuditLog> kafkaTemplate;

    public AuditProducer(KafkaTemplate<String, AuditLog> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendAuditLog(AuditLog auditLog) {
        log.info("[KAFKA] Sending Audit Log for Transaction: {}", auditLog.getTransactionId());
        kafkaTemplate.send(TOPIC, String.valueOf(auditLog.getTransactionId()), auditLog);
    }
}
