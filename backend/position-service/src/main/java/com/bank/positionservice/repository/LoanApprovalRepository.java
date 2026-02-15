package com.bank.positionservice.repository;

import com.bank.positionservice.entity.LoanApproval;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LoanApprovalRepository extends JpaRepository<LoanApproval, Long> {
    
    Optional<LoanApproval> findByLoanRequestId(Long loanRequestId);
    
    List<LoanApproval> findByApprovedBy(String approvedBy);
    
    List<LoanApproval> findByStatus(LoanApproval.ApprovalStatus status);
    
    @Query("SELECT la FROM LoanApproval la WHERE la.loanRequestId IN :loanRequestIds")
    List<LoanApproval> findByLoanRequestIdIn(@Param("loanRequestIds") List<Long> loanRequestIds);
    
    @Query("SELECT COUNT(la) FROM LoanApproval la WHERE la.status = :status")
    long countByStatus(@Param("status") LoanApproval.ApprovalStatus status);
} 