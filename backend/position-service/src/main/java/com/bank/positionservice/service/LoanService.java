package com.bank.positionservice.service;

import com.bank.positionservice.dto.LoanApprovalDto;
import com.bank.positionservice.dto.LoanRequestDto;
import com.bank.positionservice.dto.TransactionRequestDto;
import com.bank.positionservice.entity.*;
import com.bank.positionservice.repository.*;
import com.bank.positionservice.kafka.NotificationProducer;
import com.bank.positionservice.dto.NotificationRequest;
import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.logging.Logger;

@Service
public class LoanService {
    
    private static final Logger log = Logger.getLogger(LoanService.class.getName());
    
    private final LoanRequestRepository loanRequestRepository;
    private final LoanApprovalRepository loanApprovalRepository;
    private final AccountRepository accountRepository;
    private final TransactionService transactionService;
    private final BalanceService balanceService;
    private final EMIService emiService;
    private final NotificationProducer notificationProducer;
    
    @Autowired
    public LoanService(LoanRequestRepository loanRequestRepository,
                      LoanApprovalRepository loanApprovalRepository,
                      AccountRepository accountRepository,
                      TransactionService transactionService,
                      BalanceService balanceService,
                      EMIService emiService,
                      NotificationProducer notificationProducer) {
        this.loanRequestRepository = loanRequestRepository;
        this.loanApprovalRepository = loanApprovalRepository;
        this.accountRepository = accountRepository;
        this.transactionService = transactionService;
        this.balanceService = balanceService;
        this.emiService = emiService;
        this.notificationProducer = notificationProducer;
    }
    
    public LoanRequestDto createLoanRequest(LoanRequestDto loanRequestDto) {
        // Validate account exists
        Optional<Account> account = accountRepository.findByAccountNumber(loanRequestDto.getAccountNumber());
        if (account.isEmpty()) {
            throw new RuntimeException("Account not found: " + loanRequestDto.getAccountNumber());
        }
        
        // Create loan request entity
        LoanRequest loanRequest = new LoanRequest();
        loanRequest.setAccountNumber(loanRequestDto.getAccountNumber());
        loanRequest.setAmount(loanRequestDto.getAmount());
        loanRequest.setInterestRate(loanRequestDto.getInterestRate());
        loanRequest.setDurationYears(loanRequestDto.getDurationYears());
        loanRequest.setReason(loanRequestDto.getReason());
        loanRequest.setStatus(LoanRequest.LoanStatus.REQUESTED);
        loanRequest.setCreatedBy(loanRequestDto.getAccountNumber()); // Using account number as created by
        
        LoanRequest savedLoanRequest = loanRequestRepository.save(loanRequest);
        
        log.info("Loan request created with ID: " + savedLoanRequest.getId() + " for account: " + loanRequestDto.getAccountNumber());
        
        sendLoanNotification(account.get(), "LOAN_REQUESTED", savedLoanRequest);
        
        return convertToDto(savedLoanRequest);
    }
    
    @Transactional
    public LoanRequestDto approveLoan(Long loanRequestId, LoanApprovalDto approvalDto, String approvedBy) {
        // Get loan request
        LoanRequest loanRequest = loanRequestRepository.findById(loanRequestId)
                .orElseThrow(() -> new RuntimeException("Loan request not found: " + loanRequestId));
        
        if (loanRequest.getStatus() != LoanRequest.LoanStatus.REQUESTED) {
            throw new RuntimeException("Loan request is not in REQUESTED status");
        }
        
        // Calculate compound interest if approved
        if (approvalDto.getStatus() == LoanApproval.ApprovalStatus.APPROVED) {
            BigDecimal totalPayable = calculateCompoundInterest(
                loanRequest.getAmount(), 
                loanRequest.getInterestRate(), 
                loanRequest.getDurationYears()
            );
            loanRequest.setTotalPayable(totalPayable);
            loanRequest.setStatus(LoanRequest.LoanStatus.APPROVED);
        } else {
            loanRequest.setStatus(LoanRequest.LoanStatus.REJECTED);
        }
        
        loanRequest.setUpdatedBy(approvedBy);
        LoanRequest updatedLoanRequest = loanRequestRepository.save(loanRequest);
        
        // Create approval record
        LoanApproval approval = new LoanApproval();
        approval.setLoanRequestId(loanRequestId);
        approval.setStatus(approvalDto.getStatus());
        approval.setApprovedBy(approvedBy);
        approval.setComment(approvalDto.getComment());
        loanApprovalRepository.save(approval);
        
        log.info("Loan request " + loanRequestId + " " + approvalDto.getStatus() + " by " + approvedBy);
        
        accountRepository.findByAccountNumber(updatedLoanRequest.getAccountNumber())
            .ifPresent(acc -> sendLoanNotification(acc, "LOAN_" + approvalDto.getStatus().name(), updatedLoanRequest));
        
        return convertToDto(updatedLoanRequest);
    }
    
    @Transactional
    public LoanRequestDto disburseLoan(Long loanRequestId, String disbursedBy) {
        // Get loan request
        LoanRequest loanRequest = loanRequestRepository.findById(loanRequestId)
                .orElseThrow(() -> new RuntimeException("Loan request not found: " + loanRequestId));
        
        if (loanRequest.getStatus() != LoanRequest.LoanStatus.APPROVED) {
            throw new RuntimeException("Loan request is not approved for disbursement");
        }
        
        // Create transaction for disbursement
        TransactionRequestDto transactionDto = new TransactionRequestDto();
        transactionDto.setType("DEPOSIT");
        transactionDto.setSenderAccount("SYSTEM");
        transactionDto.setReceiverAccount(loanRequest.getAccountNumber());
        transactionDto.setAmount(loanRequest.getAmount());
        transactionDto.setDescription("Loan disbursement - Loan ID: " + loanRequestId);
        
        // Process transaction
        transactionService.createTransaction(transactionDto);
        
        // Update loan status
        loanRequest.setStatus(LoanRequest.LoanStatus.DISBURSED);
        loanRequest.setDisbursedDate(LocalDate.now());
        loanRequest.setUpdatedBy(disbursedBy);
        
        LoanRequest updatedLoanRequest = loanRequestRepository.save(loanRequest);
        
        // Generate EMIs for the disbursed loan
        try {
            emiService.generateEMIsForLoan(loanRequestId, disbursedBy);
            log.info("EMIs generated successfully for loan ID: " + loanRequestId);
        } catch (Exception e) {
            log.severe("Failed to generate EMIs for loan ID: " + loanRequestId + ". Error: " + e.getMessage());
            // Note: We don't rollback the disbursement transaction as it's already processed
            // EMIs can be generated manually later if needed
        }
        
        log.info("Loan " + loanRequestId + " disbursed to account " + loanRequest.getAccountNumber() + " by " + disbursedBy);
        
        accountRepository.findByAccountNumber(updatedLoanRequest.getAccountNumber())
            .ifPresent(acc -> sendLoanNotification(acc, "LOAN_DISBURSED", updatedLoanRequest));
        
        return convertToDto(updatedLoanRequest);
    }
    
    public List<LoanRequestDto> getAllLoanRequests() {
        return loanRequestRepository.findAll().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    public List<LoanRequestDto> getLoanRequestsByStatus(LoanRequest.LoanStatus status) {
        return loanRequestRepository.findByStatus(status).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    public List<LoanRequestDto> getLoanRequestsByAccount(String accountNumber) {
        return loanRequestRepository.findByAccountNumberOrderByCreatedAtDesc(accountNumber).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    public LoanRequestDto getLoanRequestById(Long id) {
        LoanRequest loanRequest = loanRequestRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Loan request not found: " + id));
        return convertToDto(loanRequest);
    }
    
    public List<LoanRequestDto> getPendingLoanRequests() {
        return getLoanRequestsByStatus(LoanRequest.LoanStatus.REQUESTED);
    }
    
    public List<LoanRequestDto> getApprovedLoanRequests() {
        return getLoanRequestsByStatus(LoanRequest.LoanStatus.APPROVED);
    }
    
    public List<LoanRequestDto> getDisbursedLoanRequests() {
        return getLoanRequestsByStatus(LoanRequest.LoanStatus.DISBURSED);
    }
    
    public Optional<LoanApprovalDto> getLoanApproval(Long loanRequestId) {
        return loanApprovalRepository.findByLoanRequestId(loanRequestId)
                .map(this::convertApprovalToDto);
    }
    
    /**
     * Calculate compound interest using the formula: A = P × (1 + r/100)^n
     * @param principal - loan amount (P)
     * @param interestRate - annual interest rate (r)
     * @param durationYears - duration in years (n)
     * @return total amount payable
     */
    private BigDecimal calculateCompoundInterest(BigDecimal principal, BigDecimal interestRate, Integer durationYears) {
        // A = P × (1 + r/100)^n
        BigDecimal rate = interestRate.divide(BigDecimal.valueOf(100), 10, RoundingMode.HALF_UP);
        BigDecimal onePlusRate = BigDecimal.ONE.add(rate);
        
        // Calculate (1 + r/100)^n
        BigDecimal compound = onePlusRate.pow(durationYears);
        
        // Calculate final amount A = P × compound
        BigDecimal totalAmount = principal.multiply(compound);
        
        return totalAmount.setScale(2, RoundingMode.HALF_UP);
    }
    
    private LoanRequestDto convertToDto(LoanRequest loanRequest) {
        LoanRequestDto dto = new LoanRequestDto();
        dto.setId(loanRequest.getId());
        dto.setAccountNumber(loanRequest.getAccountNumber());
        dto.setAmount(loanRequest.getAmount());
        dto.setInterestRate(loanRequest.getInterestRate());
        dto.setDurationYears(loanRequest.getDurationYears());
        dto.setReason(loanRequest.getReason());
        dto.setStatus(loanRequest.getStatus());
        dto.setTotalPayable(loanRequest.getTotalPayable());
        dto.setDisbursedDate(loanRequest.getDisbursedDate());
        dto.setCreatedBy(loanRequest.getCreatedBy());
        dto.setCreatedAt(loanRequest.getCreatedAt());
        dto.setUpdatedBy(loanRequest.getUpdatedBy());
        dto.setUpdatedAt(loanRequest.getUpdatedAt());
        
        // Add account holder information
        Optional<Account> account = accountRepository.findByAccountNumber(loanRequest.getAccountNumber());
        if (account.isPresent()) {
            dto.setAccountHolderName(account.get().getAccountHolderName());
            dto.setEmail(account.get().getEmail());
            dto.setMobileNumber(account.get().getMobileNumber());
        }
        
        return dto;
    }
    
    private LoanApprovalDto convertApprovalToDto(LoanApproval approval) {
        LoanApprovalDto dto = new LoanApprovalDto();
        dto.setId(approval.getId());
        dto.setLoanRequestId(approval.getLoanRequestId());
        dto.setStatus(approval.getStatus());
        dto.setApprovedBy(approval.getApprovedBy());
        dto.setComment(approval.getComment());
        dto.setApprovedAt(approval.getApprovedAt());
        return dto;
    }

    private void sendLoanNotification(Account account, String templateId, LoanRequest loan) {
        if (account.getEmail() == null || account.getEmail().isEmpty()) return;
        try {
            NotificationRequest request = new NotificationRequest();
            request.setUserId(account.getEmail());
            request.setChannel("EMAIL");
            request.setTemplateId(templateId);
            
            Map<String, String> data = new HashMap<>();
            data.put("accountNumber", loan.getAccountNumber());
            data.put("amount", loan.getAmount().toString());
            data.put("status", loan.getStatus().name());
            request.setData(data);
            
            notificationProducer.sendNotification(request);
        } catch (Exception e) {
            log.warning("Failed to send loan notification for " + loan.getId() + ": " + e.getMessage());
        }
    }
} 