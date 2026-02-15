package com.bank.positionservice.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Data
public class AuditLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long transactionId;
    private String senderAccount;
    private String receiverAccount;
    private BigDecimal amount;
    private String type;
    private String status;
    private LocalDateTime timestamp;
    private String eventType; // e.g., TRANSACTION_CREATED, BALANCE_UPDATED
    
    @Column(length = 2000)
    private String metadata; // JSON string for additional context
}
