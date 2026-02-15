package com.bank.positionservice.repository;

import com.bank.positionservice.entity.LoanRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LoanRequestRepository extends JpaRepository<LoanRequest, Long> {
    
    List<LoanRequest> findByAccountNumber(String accountNumber);
    
    List<LoanRequest> findByStatus(LoanRequest.LoanStatus status);
    
    List<LoanRequest> findByAccountNumberAndStatus(String accountNumber, LoanRequest.LoanStatus status);
    
    List<LoanRequest> findByAccountNumberAndStatusIn(String accountNumber, List<LoanRequest.LoanStatus> statuses);
    
    @Query("SELECT lr FROM LoanRequest lr WHERE lr.status IN :statuses ORDER BY lr.createdAt DESC")
    List<LoanRequest> findByStatusInOrderByCreatedAtDesc(@Param("statuses") List<LoanRequest.LoanStatus> statuses);
    
    @Query("SELECT COUNT(lr) FROM LoanRequest lr WHERE lr.status = :status")
    long countByStatus(@Param("status") LoanRequest.LoanStatus status);
    
    @Query("SELECT lr FROM LoanRequest lr WHERE lr.accountNumber = :accountNumber ORDER BY lr.createdAt DESC")
    List<LoanRequest> findByAccountNumberOrderByCreatedAtDesc(@Param("accountNumber") String accountNumber);
} 