package com.bank.notificationservice.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class AuditLogEvent {
    private Long id;
    private Long transactionId;
    private String senderAccount;
    private String receiverAccount;
    private BigDecimal amount;
    private String type;
    private String status;
    private LocalDateTime timestamp;
    private String eventType;
    private String metadata;
}
