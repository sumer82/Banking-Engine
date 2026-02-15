package com.bank.positionservice.service;

import com.bank.positionservice.dto.LoanEMIDto;
import com.bank.positionservice.dto.LoanSummaryDto;
import com.bank.positionservice.entity.LoanEMI;
import com.bank.positionservice.entity.LoanRequest;
import com.bank.positionservice.entity.EMIStatus;
import com.bank.positionservice.repository.LoanEMIRepository;
import com.bank.positionservice.repository.LoanRequestRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.logging.Logger;
import java.util.stream.Collectors;

@Service
public class EMIService {
    
    private static final Logger logger = Logger.getLogger(EMIService.class.getName());
    
    private final LoanEMIRepository loanEMIRepository;
    private final LoanRequestRepository loanRequestRepository;
    
    @Autowired
    public EMIService(LoanEMIRepository loanEMIRepository, LoanRequestRepository loanRequestRepository) {
        this.loanEMIRepository = loanEMIRepository;
        this.loanRequestRepository = loanRequestRepository;
    }
    
    /**
     * Generate EMIs for a disbursed loan
     */
    @Transactional
    public void generateEMIsForLoan(Long loanRequestId, String createdBy) {
        logger.info("Generating EMIs for loan ID: " + loanRequestId);
        
        Optional<LoanRequest> loanOptional = loanRequestRepository.findById(loanRequestId);
        if (!loanOptional.isPresent()) {
            throw new RuntimeException("Loan request not found with ID: " + loanRequestId);
        }
        
        LoanRequest loan = loanOptional.get();
        if (loan.getTotalPayable() == null || loan.getDisbursedDate() == null) {
            throw new RuntimeException("Loan must have total payable amount and disbursed date to generate EMIs");
        }
        
        // Check if EMIs already exist
        List<LoanEMI> existingEMIs = loanEMIRepository.findByLoanRequestIdOrderByInstallmentNoAsc(loanRequestId);
        if (!existingEMIs.isEmpty()) {
            logger.warning("EMIs already exist for loan ID: " + loanRequestId);
            return;
        }
        
        int totalEMIs = loan.getDurationYears() * 12;
        BigDecimal monthlyEMIAmount = loan.getTotalPayable().divide(BigDecimal.valueOf(totalEMIs), 2, RoundingMode.HALF_UP);
        
        LocalDate currentDueDate = loan.getDisbursedDate().plusMonths(1).withDayOfMonth(1); // First EMI due on 1st of next month
        
        for (int i = 1; i <= totalEMIs; i++) {
            LoanEMI emi = new LoanEMI();
            emi.setLoanRequest(loan);
            emi.setInstallmentNo(i);
            emi.setDueDate(currentDueDate);
            emi.setAmount(monthlyEMIAmount);
            emi.setStatus(EMIStatus.PENDING);
            emi.setCreatedBy(createdBy);
            emi.setUpdatedBy(createdBy);
            
            loanEMIRepository.save(emi);
            
            // Move to next month
            currentDueDate = currentDueDate.plusMonths(1);
        }
        
        // Update loan status to ACTIVE
        loan.setStatus(LoanRequest.LoanStatus.ACTIVE);
        loan.setUpdatedBy(createdBy);
        loanRequestRepository.save(loan);
        
        logger.info("Generated " + totalEMIs + " EMIs for loan ID: " + loanRequestId);
    }
    
    /**
     * Pay an EMI
     */
    @Transactional
    public LoanEMIDto payEMI(Long emiId, String paidBy, String remarks) {
        logger.info("Processing EMI payment for EMI ID: " + emiId);
        
        Optional<LoanEMI> emiOptional = loanEMIRepository.findById(emiId);
        if (!emiOptional.isPresent()) {
            throw new RuntimeException("EMI not found with ID: " + emiId);
        }
        
        LoanEMI emi = emiOptional.get();
        if (emi.getStatus() == EMIStatus.PAID) {
            throw new RuntimeException("EMI is already paid");
        }
        
        emi.setStatus(EMIStatus.PAID);
        emi.setPaidDate(LocalDate.now());
        emi.setRemarks(remarks);
        emi.setUpdatedBy(paidBy);
        
        LoanEMI savedEMI = loanEMIRepository.save(emi);
        
        // Check if all EMIs are paid and update loan status
        checkAndUpdateLoanCompletion(emi.getLoanRequest().getId());
        
        logger.info("EMI payment processed successfully for EMI ID: " + emiId);
        return convertToDto(savedEMI);
    }
    
    /**
     * Get all EMIs for a loan
     */
    public List<LoanEMIDto> getEMIsForLoan(Long loanRequestId) {
        List<LoanEMI> emis = loanEMIRepository.findByLoanRequestIdOrderByInstallmentNoAsc(loanRequestId);
        return emis.stream().map(this::convertToDto).collect(Collectors.toList());
    }
    
    /**
     * Get EMIs for an account
     */
    public List<LoanEMIDto> getEMIsForAccount(String accountNumber) {
        List<LoanEMI> emis = loanEMIRepository.findByAccountNumber(accountNumber);
        return emis.stream().map(this::convertToDto).collect(Collectors.toList());
    }
    
    /**
     * Get loan summary with EMI statistics
     */
    public LoanSummaryDto getLoanSummary(Long loanRequestId) {
        Optional<LoanRequest> loanOptional = loanRequestRepository.findById(loanRequestId);
        if (!loanOptional.isPresent()) {
            throw new RuntimeException("Loan request not found with ID: " + loanRequestId);
        }
        
        LoanRequest loan = loanOptional.get();
        LoanSummaryDto summary = convertToSummaryDto(loan);
        
        // Get EMI statistics
        List<LoanEMI> emis = loanEMIRepository.findByLoanRequestIdOrderByInstallmentNoAsc(loanRequestId);
        
        if (!emis.isEmpty()) {
            long paidCount = emis.stream().filter(emi -> emi.getStatus() == EMIStatus.PAID).count();
            long pendingCount = emis.stream().filter(emi -> emi.getStatus() == EMIStatus.PENDING).count();
            long overdueCount = emis.stream().filter(emi -> emi.isOverdue()).count();
            
            summary.setPaidEMICount((int) paidCount);
            summary.setPendingEMICount((int) pendingCount);
            summary.setOverdueEMICount((int) overdueCount);
            
            // Get last paid EMI date
            emis.stream()
                .filter(emi -> emi.getStatus() == EMIStatus.PAID && emi.getPaidDate() != null)
                .max((e1, e2) -> e1.getPaidDate().compareTo(e2.getPaidDate()))
                .ifPresent(emi -> summary.setLastEMIPaidDate(emi.getPaidDate()));
            
            // Get next due EMI date
            emis.stream()
                .filter(emi -> emi.getStatus() == EMIStatus.PENDING)
                .min((e1, e2) -> e1.getDueDate().compareTo(e2.getDueDate()))
                .ifPresent(emi -> summary.setNextEMIDueDate(emi.getDueDate()));
            
            // Calculate total amount paid
            BigDecimal totalPaid = emis.stream()
                .filter(emi -> emi.getStatus() == EMIStatus.PAID)
                .map(LoanEMI::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            summary.setTotalAmountPaid(totalPaid);
            
            if (loan.getTotalPayable() != null) {
                summary.setAmountRemaining(loan.getTotalPayable().subtract(totalPaid));
            }
        }
        
        return summary;
    }
    
    /**
     * Get all loan summaries for an account
     */
    public List<LoanSummaryDto> getLoanSummariesForAccount(String accountNumber) {
        List<LoanRequest> loans = loanRequestRepository.findByAccountNumberAndStatusIn(
            accountNumber, 
            List.of(LoanRequest.LoanStatus.DISBURSED, LoanRequest.LoanStatus.ACTIVE, LoanRequest.LoanStatus.COMPLETED)
        );
        
        return loans.stream()
            .map(loan -> getLoanSummary(loan.getId()))
            .collect(Collectors.toList());
    }
    
    /**
     * Update overdue EMIs
     */
    @Transactional
    public void updateOverdueEMIs() {
        logger.info("Updating overdue EMIs");
        
        List<LoanEMI> overdueEMIs = loanEMIRepository.findOverdueEMIs(LocalDate.now());
        
        for (LoanEMI emi : overdueEMIs) {
            if (emi.getStatus() == EMIStatus.PENDING) {
                emi.setStatus(EMIStatus.OVERDUE);
                emi.setUpdatedBy("SYSTEM");
                loanEMIRepository.save(emi);
            }
        }
        
        logger.info("Updated " + overdueEMIs.size() + " overdue EMIs");
    }
    
    /**
     * Get EMIs due in next N days
     */
    public List<LoanEMIDto> getEMIsDueInDays(int days) {
        LocalDate startDate = LocalDate.now();
        LocalDate endDate = startDate.plusDays(days);
        
        List<LoanEMI> emis = loanEMIRepository.findEMIsDueInRange(startDate, endDate);
        return emis.stream().map(this::convertToDto).collect(Collectors.toList());
    }
    
    /**
     * Check and update loan completion status
     */
    private void checkAndUpdateLoanCompletion(Long loanRequestId) {
        Long pendingCount = loanEMIRepository.countPendingEMIsByLoanId(loanRequestId);
        
        if (pendingCount == 0) {
            Optional<LoanRequest> loanOptional = loanRequestRepository.findById(loanRequestId);
            if (loanOptional.isPresent()) {
                LoanRequest loan = loanOptional.get();
                loan.setStatus(LoanRequest.LoanStatus.COMPLETED);
                loan.setUpdatedBy("SYSTEM");
                loanRequestRepository.save(loan);
                
                logger.info("Loan completed: " + loanRequestId);
            }
        }
    }
    
    /**
     * Convert LoanEMI entity to DTO
     */
    private LoanEMIDto convertToDto(LoanEMI emi) {
        LoanEMIDto dto = new LoanEMIDto();
        dto.setId(emi.getId());
        dto.setLoanRequestId(emi.getLoanRequest().getId());
        dto.setInstallmentNo(emi.getInstallmentNo());
        dto.setDueDate(emi.getDueDate());
        dto.setAmount(emi.getAmount());
        dto.setStatus(emi.getStatus());
        dto.setPaidDate(emi.getPaidDate());
        dto.setRemarks(emi.getRemarks());
        dto.setCreatedAt(emi.getCreatedAt());
        dto.setUpdatedAt(emi.getUpdatedAt());
        dto.setCreatedBy(emi.getCreatedBy());
        dto.setUpdatedBy(emi.getUpdatedBy());
        dto.setOverdue(emi.isOverdue());
        return dto;
    }
    
    /**
     * Convert LoanRequest entity to LoanSummaryDto
     */
    private LoanSummaryDto convertToSummaryDto(LoanRequest loan) {
        return new LoanSummaryDto(
            loan.getId(),
            loan.getAccountNumber(),
            loan.getAmount(),
            loan.getInterestRate(),
            loan.getDurationYears(),
            loan.getReason(),
            loan.getStatus(),
            loan.getTotalPayable(),
            loan.getDisbursedDate(),
            loan.getCreatedAt()
        );
    }
} 