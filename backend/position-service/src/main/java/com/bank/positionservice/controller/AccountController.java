package com.bank.positionservice.controller;

import com.bank.positionservice.dto.AccountDto;
import com.bank.positionservice.dto.TopAccountDTO;
import com.bank.positionservice.entity.Account;
import com.bank.positionservice.service.AccountService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/position/accounts")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @PostMapping
    public ResponseEntity<Account> createAccount(@RequestBody AccountDto dto) {
        Account account = new Account();
        account.setAccountNumber(dto.getAccountNumber());
        account.setAccountHolderName(dto.getOwnerName());
        account.setBalance(dto.getBalance());
        account.setType(dto.getType());
        account.setKycStatus(dto.getKycStatus());
        account.setEmail(dto.getEmail());
        account.setMobileNumber(dto.getMobileNumber());
        account.setComment(dto.getComment());
        account.setAddress(dto.getAddress());
        
        Account createdAccount = accountService.create(account);
        return ResponseEntity.ok(createdAccount);
    }

    @GetMapping("/{accountNumber}")
    public ResponseEntity<Account> getAccountByNumber(@PathVariable String accountNumber) {
        return accountService.findByAccountNumber(accountNumber)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<List<Account>> getAllAccounts() {
        List<Account> accounts = accountService.findAll();
        return ResponseEntity.ok(accounts);
    }
    @GetMapping("/topaccounts")
    public ResponseEntity<List<TopAccountDTO>> getTopAccounts() {
        List<TopAccountDTO> accounts = accountService.findTop10RecentAccounts();
        return ResponseEntity.ok(accounts);
    }

    @PutMapping("/{accountNumber}")
    public ResponseEntity<Account> updateAccount(
            @PathVariable String accountNumber,
            @RequestBody AccountDto dto) {
        return accountService.findByAccountNumber(accountNumber)
                .map(existingAccount -> {
                    existingAccount.setAccountHolderName(dto.getOwnerName());
                    existingAccount.setType(dto.getType());
                    existingAccount.setKycStatus(dto.getKycStatus());
                    existingAccount.setEmail(dto.getEmail());
                    existingAccount.setMobileNumber(dto.getMobileNumber());
                    existingAccount.setComment(dto.getComment());
                    existingAccount.setAddress(dto.getAddress());
                    
                    Account updatedAccount = accountService.update(existingAccount);
                    return ResponseEntity.ok(updatedAccount);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{accountNumber}")
    public ResponseEntity<Void> deleteAccount(@PathVariable String accountNumber) {
        return accountService.findByAccountNumber(accountNumber)
                .map(account -> {
                    accountService.delete(account.getId());
                    return ResponseEntity.ok().<Void>build();
                })
                .orElse(ResponseEntity.notFound().build());
    }
} 