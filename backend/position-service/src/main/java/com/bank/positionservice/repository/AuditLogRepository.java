package com.bank.positionservice.repository;

import com.bank.positionservice.entity.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
    List<AuditLog> findByTransactionId(Long transactionId);
    List<AuditLog> findBySenderAccount(String accountNumber);
    List<AuditLog> findByReceiverAccount(String accountNumber);
}
