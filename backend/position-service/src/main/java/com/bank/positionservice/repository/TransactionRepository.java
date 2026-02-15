package com.bank.positionservice.repository;

import com.bank.positionservice.dto.TransactionSummaryDTO;
import com.bank.positionservice.entity.Transaction;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
	List<Transaction> findTop10ByOrderByTimestampDesc();
	List<Transaction> findBySenderAccountOrReceiverAccount(String sender, String receiver);
	
	@Query("""
	        SELECT new com.bank.positionservice.dto.TransactionSummaryDTO(
	            FUNCTION('TO_CHAR', t.createdAt, 'DD'),
	            SUM(CASE WHEN t.type = 'DEPOSIT' THEN t.amount ELSE 0 END),
	            SUM(CASE WHEN t.type = 'WITHDRAWAL' THEN t.amount ELSE 0 END)
	        )
	        FROM Transaction t
	        GROUP BY FUNCTION('TO_CHAR', t.createdAt, 'DD')
	        ORDER BY MIN(t.createdAt)
	    """)
	    List<TransactionSummaryDTO> getDailySummary();

	    @Query("""
	        SELECT new com.bank.positionservice.dto.TransactionSummaryDTO(
	            FUNCTION('TO_CHAR', t.createdAt, 'Mon'),
	            SUM(CASE WHEN t.type = 'DEPOSIT' THEN t.amount ELSE 0 END),
	            SUM(CASE WHEN t.type = 'WITHDRAWAL' THEN t.amount ELSE 0 END)
	        )
	        FROM Transaction t
	        GROUP BY FUNCTION('TO_CHAR', t.createdAt, 'Mon')
	        ORDER BY MIN(t.createdAt)
	    """)
	    List<TransactionSummaryDTO> getMonthlySummary();

	    @Query("""
	        SELECT new com.bank.positionservice.dto.TransactionSummaryDTO(
	            FUNCTION('TO_CHAR', t.createdAt, 'YYYY'),
	            SUM(CASE WHEN t.type = 'DEPOSIT' THEN t.amount ELSE 0 END),
	            SUM(CASE WHEN t.type = 'WITHDRAWAL' THEN t.amount ELSE 0 END)
	        )
	        FROM Transaction t
	        GROUP BY FUNCTION('TO_CHAR', t.createdAt, 'YYYY')
	        ORDER BY MIN(t.createdAt)
	    """)
	    List<TransactionSummaryDTO> getYearlySummary();

}

