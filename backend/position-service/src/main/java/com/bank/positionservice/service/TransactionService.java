package com.bank.positionservice.service;

import com.bank.positionservice.dto.TransactionRequestDto;
import com.bank.positionservice.dto.TransactionResponseDto;
import com.bank.positionservice.dto.TransactionSummaryDTO;
import com.bank.positionservice.entity.Account;
import com.bank.positionservice.entity.Transaction;
import com.bank.positionservice.repository.TransactionRepository;
import com.bank.positionservice.repository.AccountRepository;
import com.bank.positionservice.repository.BalanceRepository;
import com.bank.positionservice.kafka.NotificationProducer;
import com.bank.positionservice.kafka.AuditProducer;
import com.bank.positionservice.entity.AuditLog;
import com.bank.positionservice.repository.AuditLogRepository;
import com.bank.positionservice.dto.NotificationRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.HashMap;
import java.util.Map;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class TransactionService {

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private BalanceRepository balanceRepository;

    @Autowired
    private NotificationProducer notificationProducer;

    @Autowired
    private AuditLogRepository auditLogRepository;

    @Autowired
    private AuditProducer auditProducer;

//    @Transactional
//    public TransactionResponseDto createTransaction(TransactionRequestDto request) {
//        String sender = request.getSenderAccount();
//        String receiver = request.getReceiverAccount();
//        BigDecimal amount = request.getAmount();
//        String type = request.getType();
//
//        // Validate accounts based on transaction type
//        if ("TRANSFER".equals(type) || "WITHDRAWAL".equals(type)) {
//            if (sender == null || !accountRepository.existsByAccountNumber(sender)) {
//                throw new RuntimeException("Sender account not found");
//            }
//        }
//
//        if ("TRANSFER".equals(type) || "DEPOSIT".equals(type)) {
//            if (receiver == null || !accountRepository.existsByAccountNumber(receiver)) {
//                throw new RuntimeException("Receiver account not found");
//            }
//        }
//
//        Balance senderBalance = null;
//        if ("TRANSFER".equals(type) || "WITHDRAWAL".equals(type)) {
//            senderBalance = balanceRepository.findByAccountNumber(sender)
//                .orElseThrow(() -> new RuntimeException("Sender balance not found"));
//            if (senderBalance.getBalance().compareTo(amount) < 0) {
//                throw new RuntimeException("Insufficient balance in sender account");
//            }
//        }
//
//        Balance receiverBalance = null;
//        if ("TRANSFER".equals(type) || "DEPOSIT".equals(type)) {
//            receiverBalance = balanceRepository.findByAccountNumber(receiver)
//                .orElseThrow(() -> new RuntimeException("Receiver balance not found"));
//        }
//
//        // Update balances
//        if (senderBalance != null) {
//            senderBalance.setBalance(senderBalance.getBalance().subtract(amount));
//            senderBalance.setUpdatedAt(LocalDateTime.now());
//            balanceRepository.save(senderBalance);
//        }
//
//        if (receiverBalance != null) {
//            receiverBalance.setBalance(receiverBalance.getBalance().add(amount));
//            receiverBalance.setUpdatedAt(LocalDateTime.now());
//            balanceRepository.save(receiverBalance);
//        }
//
//        // Save transaction
//        Transaction txn = new Transaction();
//        txn.setSenderAccount(sender);
//        txn.setReceiverAccount(receiver);
//        txn.setAmount(amount);
//        txn.setType(type);
//        txn.setStatus("SUCCESS");
//        txn.setDescription(request.getDescription());
//        txn.setTimestamp(LocalDateTime.now());
//        txn.setCreatedBy("system");
//        txn.setCreatedAt(LocalDateTime.now());
//        txn.setUpdatedBy("system");
//        txn.setUpdatedAt(LocalDateTime.now());
//
//        Transaction savedTransaction = transactionRepository.save(txn);
//        return mapToResponse(savedTransaction);
//    }
    @Transactional
    public TransactionResponseDto createTransaction(TransactionRequestDto request) {
        String senderNo = request.getSenderAccount();
        String receiverNo = request.getReceiverAccount();
        BigDecimal amount = request.getAmount();
        String type = request.getType();

        Account sender = null;
        Account receiver = null;

        // 1. Fetch and Validate Accounts with Pessimistic Locking
        if ("TRANSFER".equals(type) || "WITHDRAWAL".equals(type)) {
            sender = accountRepository.findByAccountNumberWithLock(senderNo)
                    .orElseThrow(() -> new RuntimeException("Sender account " + senderNo + " not found"));

            if (sender.getBalance().compareTo(amount) < 0) {
                throw new RuntimeException("Insufficient balance in account: " + senderNo);
            }
        }

        if ("TRANSFER".equals(type) || "DEPOSIT".equals(type)) {
            receiver = accountRepository.findByAccountNumberWithLock(receiverNo)
                    .orElseThrow(() -> new RuntimeException("Receiver account " + receiverNo + " not found"));
        }

        // 2. Perform Atomic Balance Updates
        if (sender != null) {
            sender.setBalance(sender.getBalance().subtract(amount));
            // No need to manually save if using @Transactional + JPA Managed Entities,
            // but explicit save is fine for clarity.
            accountRepository.save(sender);
        }

        if (receiver != null) {
            receiver.setBalance(receiver.getBalance().add(amount));
            accountRepository.save(receiver);
        }

        // 3. Persist the Transaction Audit Log
        Transaction txn = new Transaction();
        txn.setSenderAccount(senderNo);
        txn.setReceiverAccount(receiverNo);
        txn.setAmount(amount);
        txn.setType(type);
        txn.setStatus("SUCCESS");
        txn.setDescription(request.getDescription());
        txn.setTimestamp(LocalDateTime.now());
        txn.setCreatedBy("system");
        txn.setCreatedAt(LocalDateTime.now());
        txn.setUpdatedBy("system");
        txn.setUpdatedAt(LocalDateTime.now());

        Transaction savedTransaction = transactionRepository.save(txn);

        // 3.1 Create and Save Detailed Audit Log
        AuditLog audit = new AuditLog();
        audit.setTransactionId(savedTransaction.getId());
        audit.setSenderAccount(senderNo);
        audit.setReceiverAccount(receiverNo);
        audit.setAmount(amount);
        audit.setType(type);
        audit.setStatus("SUCCESS");
        audit.setTimestamp(LocalDateTime.now());
        audit.setEventType("TRANSACTION_POSTED");
        auditLogRepository.save(audit);

        // 3.2 Publish Audit Event to Kafka for Real-time Processing (Reconciliation/Fraud)
        auditProducer.sendAuditLog(audit);

        // 4. Kafka Event Trigger for Real-time Notifications
        sendTransactionNotifications(sender, receiver, savedTransaction);

        return mapToResponse(savedTransaction);
    }

    private void sendTransactionNotifications(Account sender, Account receiver, Transaction txn) {
        log.info("Preparing notifications for transaction: {} [Type: {}]", txn.getId(), txn.getType());
        try {
            if (sender != null && sender.getEmail() != null) {
                log.debug("Found sender email: {}. Sending DEBIT notification.", sender.getEmail());
                NotificationRequest senderReq = new NotificationRequest();
                senderReq.setUserId(sender.getEmail());
                senderReq.setChannel("IN_APP");
                senderReq.setTemplateId("TRANSACTION_DEBIT");
                Map<String, String> data = new HashMap<>();
                data.put("amount", txn.getAmount().toString());
                data.put("type", txn.getType());
                data.put("target", receiver != null ? receiver.getAccountHolderName() : "External");
                senderReq.setData(data);
                notificationProducer.sendNotification(senderReq);
            }

            if (receiver != null && receiver.getEmail() != null) {
                log.debug("Found receiver email: {}. Sending CREDIT notification.", receiver.getEmail());
                NotificationRequest receiverReq = new NotificationRequest();
                receiverReq.setUserId(receiver.getEmail());
                receiverReq.setChannel("IN_APP");
                receiverReq.setTemplateId("TRANSACTION_CREDIT");
                Map<String, String> data = new HashMap<>();
                data.put("amount", txn.getAmount().toString());
                data.put("type", txn.getType());
                data.put("source", sender != null ? sender.getAccountHolderName() : "External");
                receiverReq.setData(data);
                notificationProducer.sendNotification(receiverReq);
            }
        } catch (Exception e) {
            log.error("CRITICAL: Failed to trigger notification event for transaction {}: {}", txn.getId(), e.getMessage(), e);
        }
    }

    private TransactionResponseDto mapToResponse(Transaction txn) {
        TransactionResponseDto dto = new TransactionResponseDto();
        dto.setId(txn.getId());
        dto.setSenderAccount(txn.getSenderAccount());
        dto.setReceiverAccount(txn.getReceiverAccount());
        dto.setAmount(txn.getAmount());
        dto.setType(txn.getType());
        dto.setStatus(txn.getStatus());
        dto.setDescription(txn.getDescription());
        dto.setTimestamp(txn.getTimestamp());
        return dto;
    }

    public List<TransactionResponseDto> getAllTransactions() {
        return transactionRepository.findAll().stream()
            .map(this::mapToResponse)
            .collect(Collectors.toList());
    }

    public List<TransactionResponseDto> getTransactionsByAccount(String accountNumber) {
        return transactionRepository.findBySenderAccountOrReceiverAccount(accountNumber, accountNumber).stream()
            .map(this::mapToResponse)
            .collect(Collectors.toList());
    }

    public TransactionResponseDto getTransactionById(Long id) {
        return transactionRepository.findById(id)
            .map(this::mapToResponse)
            .orElseThrow(() -> new RuntimeException("Transaction not found"));
    }

    public List<TransactionResponseDto> getRecentTransactions() {
        return transactionRepository.findTop10ByOrderByTimestampDesc().stream()
            .map(this::mapToResponse)
            .collect(Collectors.toList());
    }
    
    public List<TransactionSummaryDTO> getSummary(String range) {
        return switch (range.toLowerCase()) {
            case "daily" -> transactionRepository.getDailySummary();
            case "yearly" -> transactionRepository.getYearlySummary();
            default -> transactionRepository.getMonthlySummary();
        };
    }
}
