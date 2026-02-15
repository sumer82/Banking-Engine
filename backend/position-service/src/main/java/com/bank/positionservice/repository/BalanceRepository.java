package com.bank.positionservice.repository;

import com.bank.positionservice.entity.Balance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface BalanceRepository extends JpaRepository<Balance, Long> {
    
    Optional<Balance> findByAccountNumber(String accountNumber);
    
    List<Balance> findByAccountNumberIn(List<String> accountNumbers);
    
    List<Balance> findByStatus(String status);
    
    List<Balance> findByCurrency(String currency);
    
    @Query("SELECT b FROM Balance b WHERE b.currentBalance >= :minBalance")
    List<Balance> findByCurrentBalanceGreaterThanEqual(@Param("minBalance") BigDecimal minBalance);
    
    @Query("SELECT b FROM Balance b WHERE b.currentBalance <= :maxBalance")
    List<Balance> findByCurrentBalanceLessThanEqual(@Param("maxBalance") BigDecimal maxBalance);
    
    @Query("SELECT b FROM Balance b WHERE b.currentBalance BETWEEN :minBalance AND :maxBalance")
    List<Balance> findByCurrentBalanceBetween(@Param("minBalance") BigDecimal minBalance, 
                                             @Param("maxBalance") BigDecimal maxBalance);
    
    @Query("SELECT b FROM Balance b WHERE b.accountName LIKE %:accountName%")
    List<Balance> findByAccountNameContaining(@Param("accountName") String accountName);
    
    @Query("SELECT COUNT(b) FROM Balance b WHERE b.status = :status")
    long countByStatus(@Param("status") String status);
    
    @Query("SELECT SUM(b.currentBalance) FROM Balance b WHERE b.status = 'ACTIVE'")
    BigDecimal getTotalActiveBalance();
    
    @Query("SELECT AVG(b.currentBalance) FROM Balance b WHERE b.status = 'ACTIVE'")
    BigDecimal getAverageActiveBalance();
    
    @Query("SELECT b FROM Balance b WHERE b.status = 'ACTIVE' ORDER BY b.currentBalance DESC")
    List<Balance> findTopBalances();
    
    @Query("SELECT b FROM Balance b WHERE b.availableBalance < b.currentBalance")
    List<Balance> findBalancesWithHolds();
    
    boolean existsByAccountNumber(String accountNumber);
}
