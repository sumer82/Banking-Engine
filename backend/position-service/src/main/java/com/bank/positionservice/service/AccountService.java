package com.bank.positionservice.service;

import com.bank.positionservice.dto.TopAccountDTO;
import com.bank.positionservice.entity.Account;
import com.bank.positionservice.repository.AccountRepository;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class AccountService {
    private final AccountRepository repo;

    public AccountService(AccountRepository repo) {
        this.repo = repo;
    }

    public Account create(Account acc) {
        acc.setBalance(acc.getBalance() != null ? acc.getBalance() : BigDecimal.ZERO);
        return repo.save(acc);
    }
    public List<TopAccountDTO> findTop10RecentAccounts() {
    	Pageable pageable = PageRequest.of(0, 10);
        return repo.findTop10ByRecentTransactions(pageable);
    }
    public Optional<Account> findByAccountNumber(String number) {
        return repo.findByAccountNumber(number);
    }

    public void delete(Long id) {
        repo.deleteById(id);
    }

    public Account update(Account acc) {
        return repo.save(acc);
    }

    public List<Account> findAll() {
        return repo.findAll();
    }

}
