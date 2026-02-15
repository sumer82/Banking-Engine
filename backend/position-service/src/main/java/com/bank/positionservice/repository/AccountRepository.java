package com.bank.positionservice.repository;

import com.bank.positionservice.dto.TopAccountDTO;
import com.bank.positionservice.entity.Account;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT a FROM Account a WHERE a.accountNumber = :accountNumber")
    Optional<Account> findByAccountNumberWithLock(String accountNumber);

    Optional<Account> findByAccountNumber(String accountNumber);
     boolean existsByAccountNumber(String accountNumber);
     
     @Query("""
    		    SELECT new com.bank.positionservice.dto.TopAccountDTO(
    		        a.id,
    		        a.accountNumber,
    		        a.accountHolderName,
    		        a.balance
    		    )
    		    FROM Account a
    		    JOIN Transaction t
    		        ON t.senderAccount = a.accountNumber
    		        OR t.receiverAccount = a.accountNumber
    		    GROUP BY
    		        a.id,
    		        a.accountNumber,
    		        a.accountHolderName,
    		        a.balance
    		    ORDER BY MAX(t.timestamp) DESC
    		""")
    	    List<TopAccountDTO> findTop10ByRecentTransactions(Pageable pageable);
}
