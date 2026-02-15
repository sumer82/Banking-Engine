package com.bank.positionservice.repository;

import com.bank.positionservice.entity.LoanEMI;
import com.bank.positionservice.entity.EMIStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface LoanEMIRepository extends JpaRepository<LoanEMI, Long> {
    
    // Find all EMIs for a specific loan
    List<LoanEMI> findByLoanRequestIdOrderByInstallmentNoAsc(Long loanRequestId);
    
    // Find EMIs by status
    List<LoanEMI> findByLoanRequestIdAndStatusOrderByInstallmentNoAsc(Long loanRequestId, EMIStatus status);
    
    // Find overdue EMIs
    @Query("SELECT e FROM LoanEMI e WHERE e.status = 'PENDING' AND e.dueDate < :currentDate")
    List<LoanEMI> findOverdueEMIs(@Param("currentDate") LocalDate currentDate);
    
    // Find EMIs for a specific account
    @Query("SELECT e FROM LoanEMI e WHERE e.loanRequest.accountNumber = :accountNumber ORDER BY e.dueDate DESC")
    List<LoanEMI> findByAccountNumber(@Param("accountNumber") String accountNumber);
    
    // Find pending EMIs for a loan
    @Query("SELECT e FROM LoanEMI e WHERE e.loanRequest.id = :loanRequestId AND e.status = 'PENDING' ORDER BY e.installmentNo ASC")
    List<LoanEMI> findPendingEMIsByLoanId(@Param("loanRequestId") Long loanRequestId);
    
    // Count pending EMIs for a loan
    @Query("SELECT COUNT(e) FROM LoanEMI e WHERE e.loanRequest.id = :loanRequestId AND e.status = 'PENDING'")
    Long countPendingEMIsByLoanId(@Param("loanRequestId") Long loanRequestId);
    
    // Find next due EMI for a loan
    @Query("SELECT e FROM LoanEMI e WHERE e.loanRequest.id = :loanRequestId AND e.status = 'PENDING' ORDER BY e.dueDate ASC LIMIT 1")
    LoanEMI findNextDueEMI(@Param("loanRequestId") Long loanRequestId);
    
    // Find last paid EMI for a loan
    @Query("SELECT e FROM LoanEMI e WHERE e.loanRequest.id = :loanRequestId AND e.status = 'PAID' ORDER BY e.paidDate DESC LIMIT 1")
    LoanEMI findLastPaidEMI(@Param("loanRequestId") Long loanRequestId);
    
    // Calculate total amount paid for a loan
    @Query("SELECT COALESCE(SUM(e.amount), 0) FROM LoanEMI e WHERE e.loanRequest.id = :loanRequestId AND e.status = 'PAID'")
    java.math.BigDecimal calculateTotalPaidAmount(@Param("loanRequestId") Long loanRequestId);
    
    // Find EMIs due in next N days
    @Query("SELECT e FROM LoanEMI e WHERE e.status = 'PENDING' AND e.dueDate BETWEEN :startDate AND :endDate ORDER BY e.dueDate ASC")
    List<LoanEMI> findEMIsDueInRange(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
} 