package com.bank.positionservice.service;

import com.bank.positionservice.dto.BalanceDto;
import com.bank.positionservice.entity.Account;
import com.bank.positionservice.entity.Balance;
import com.bank.positionservice.repository.BalanceRepository;
import com.bank.positionservice.repository.AccountRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.logging.Logger;
import java.util.stream.Collectors;

@Service
@Transactional
public class BalanceService {
    
    private static final Logger logger = Logger.getLogger(BalanceService.class.getName());
    
    private final BalanceRepository balanceRepository;
    private final AccountRepository accountRepository;
    
    public BalanceService(BalanceRepository balanceRepository, AccountRepository accountRepository) {
        this.balanceRepository = balanceRepository;
        this.accountRepository = accountRepository;
    }

    // Legacy methods for backward compatibility
    public void debit(Account account, BigDecimal amount) {
        account.setBalance(account.getBalance().subtract(amount));
        updateAccountBalance(account.getAccountNumber(), account.getBalance());
    }

    public void credit(Account account, BigDecimal amount) {
        account.setBalance(account.getBalance().add(amount));
        updateAccountBalance(account.getAccountNumber(), account.getBalance());
    }
    
    // New comprehensive balance management methods
    
    public List<BalanceDto> getAllBalances() {
        logger.info("Fetching all balances");
        List<Balance> balances = balanceRepository.findAll();
        return balances.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    public Optional<BalanceDto> getBalanceById(Long id) {
        logger.info("Fetching balance by ID: " + id);
        return balanceRepository.findById(id)
                .map(this::convertToDto);
    }
    
    public Optional<BalanceDto> getBalanceByAccountNumber(String accountNumber) {
        logger.info("Fetching balance for account: " + accountNumber);
        return balanceRepository.findByAccountNumber(accountNumber)
                .map(this::convertToDto);
    }
    
    public List<BalanceDto> getBalancesByAccountNumbers(List<String> accountNumbers) {
        logger.info("Fetching balances for multiple accounts: " + accountNumbers.size());
        List<Balance> balances = balanceRepository.findByAccountNumberIn(accountNumbers);
        return balances.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    public BalanceDto createBalance(BalanceDto balanceDto) {
        logger.info("Creating new balance for account: " + balanceDto.getAccountNumber());
        
        // Check if balance already exists for this account
        if (balanceRepository.existsByAccountNumber(balanceDto.getAccountNumber())) {
            throw new RuntimeException("Balance already exists for account: " + balanceDto.getAccountNumber());
        }
        
        // Get account details if account name not provided
        if (balanceDto.getAccountName() == null || balanceDto.getAccountName().trim().isEmpty()) {
            Optional<Account> accountOpt = accountRepository.findByAccountNumber(balanceDto.getAccountNumber());
            if (accountOpt.isPresent()) {
                balanceDto.setAccountName(accountOpt.get().getAccountHolderName());
            }
        }
        
        Balance balance = convertToEntity(balanceDto);
        Balance savedBalance = balanceRepository.save(balance);
        
        // Also update the account balance for consistency
        updateAccountBalance(savedBalance.getAccountNumber(), savedBalance.getCurrentBalance());
        
        logger.info("Balance created successfully for account: " + savedBalance.getAccountNumber());
        return convertToDto(savedBalance);
    }
    
    public BalanceDto updateBalance(Long id, BalanceDto balanceDto) {
        logger.info("Updating balance with ID: " + id);
        
        Optional<Balance> existingBalanceOpt = balanceRepository.findById(id);
        if (existingBalanceOpt.isEmpty()) {
            throw new RuntimeException("Balance not found with ID: " + id);
        }
        
        Balance existingBalance = existingBalanceOpt.get();
        
        // Update fields
        if (balanceDto.getAccountName() != null) {
            existingBalance.setAccountName(balanceDto.getAccountName());
        }
        if (balanceDto.getCurrentBalance() != null) {
            existingBalance.setCurrentBalance(balanceDto.getCurrentBalance());
        }
        if (balanceDto.getAvailableBalance() != null) {
            existingBalance.setAvailableBalance(balanceDto.getAvailableBalance());
        }
        if (balanceDto.getCurrency() != null) {
            existingBalance.setCurrency(balanceDto.getCurrency());
        }
        if (balanceDto.getStatus() != null) {
            existingBalance.setStatus(balanceDto.getStatus());
        }
        if (balanceDto.getComment() != null) {
            existingBalance.setComment(balanceDto.getComment());
        }
        
        existingBalance.setUpdatedAt(LocalDateTime.now());
        Balance savedBalance = balanceRepository.save(existingBalance);
        
        // Also update the account balance for consistency
        updateAccountBalance(savedBalance.getAccountNumber(), savedBalance.getCurrentBalance());
        
        logger.info("Balance updated successfully for account: " + savedBalance.getAccountNumber());
        return convertToDto(savedBalance);
    }
    
    public void deleteBalance(Long id) {
        logger.info("Deleting balance with ID: " + id);
        
        if (!balanceRepository.existsById(id)) {
            throw new RuntimeException("Balance not found with ID: " + id);
        }
        
        balanceRepository.deleteById(id);
        logger.info("Balance deleted successfully with ID: " + id);
    }
    
    public BalanceDto addComment(Long id, String comment) {
        logger.info("Adding comment to balance with ID: " + id);
        
        Optional<Balance> balanceOpt = balanceRepository.findById(id);
        if (balanceOpt.isEmpty()) {
            throw new RuntimeException("Balance not found with ID: " + id);
        }
        
        Balance balance = balanceOpt.get();
        balance.setComment(comment);
        balance.setUpdatedAt(LocalDateTime.now());
        
        Balance savedBalance = balanceRepository.save(balance);
        logger.info("Comment added successfully to balance ID: " + id);
        return convertToDto(savedBalance);
    }
    
    public List<BalanceDto> getBalancesByStatus(String status) {
        logger.info("Fetching balances by status: " + status);
        List<Balance> balances = balanceRepository.findByStatus(status);
        return balances.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    public List<BalanceDto> getBalancesByCurrency(String currency) {
        logger.info("Fetching balances by currency: " + currency);
        List<Balance> balances = balanceRepository.findByCurrency(currency);
        return balances.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    public List<BalanceDto> getBalancesByRange(BigDecimal minBalance, BigDecimal maxBalance) {
        logger.info("Fetching balances in range: " + minBalance + " to " + maxBalance);
        List<Balance> balances = balanceRepository.findByCurrentBalanceBetween(minBalance, maxBalance);
        return balances.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    public List<BalanceDto> searchBalancesByAccountName(String accountName) {
        logger.info("Searching balances by account name: " + accountName);
        List<Balance> balances = balanceRepository.findByAccountNameContaining(accountName);
        return balances.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    public BigDecimal getTotalActiveBalance() {
        logger.info("Calculating total active balance");
        BigDecimal total = balanceRepository.getTotalActiveBalance();
        return total != null ? total : BigDecimal.ZERO;
    }
    
    public BigDecimal getAverageActiveBalance() {
        logger.info("Calculating average active balance");
        BigDecimal average = balanceRepository.getAverageActiveBalance();
        return average != null ? average : BigDecimal.ZERO;
    }
    
    public long getBalanceCountByStatus(String status) {
        logger.info("Counting balances by status: " + status);
        return balanceRepository.countByStatus(status);
    }
    
    public List<BalanceDto> getTopBalances() {
        logger.info("Fetching top balances");
        List<Balance> balances = balanceRepository.findTopBalances();
        return balances.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    public List<BalanceDto> getBalancesWithHolds() {
        logger.info("Fetching balances with holds (available < current)");
        List<Balance> balances = balanceRepository.findBalancesWithHolds();
        return balances.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    // Balance operations
    
    public BalanceDto debitBalance(String accountNumber, BigDecimal amount, String comment) {
        logger.info("Debiting balance for account: " + accountNumber + ", amount: " + amount);
        
        Optional<Balance> balanceOpt = balanceRepository.findByAccountNumber(accountNumber);
        if (balanceOpt.isEmpty()) {
            throw new RuntimeException("Balance not found for account: " + accountNumber);
        }
        
        Balance balance = balanceOpt.get();
        
        if (balance.getCurrentBalance().compareTo(amount) < 0) {
            throw new RuntimeException("Insufficient balance for debit operation");
        }
        
        balance.setCurrentBalance(balance.getCurrentBalance().subtract(amount));
        if (balance.getAvailableBalance() != null) {
            balance.setAvailableBalance(balance.getAvailableBalance().subtract(amount));
        }
        
        if (comment != null && !comment.trim().isEmpty()) {
            String existingComment = balance.getComment();
            String newComment = existingComment != null ? existingComment + "; " + comment : comment;
            balance.setComment(newComment);
        }
        
        balance.setUpdatedAt(LocalDateTime.now());
        Balance savedBalance = balanceRepository.save(balance);
        
        // Also update the account balance for consistency
        updateAccountBalance(accountNumber, savedBalance.getCurrentBalance());
        
        logger.info("Balance debited successfully for account: " + accountNumber);
        return convertToDto(savedBalance);
    }
    
    public BalanceDto creditBalance(String accountNumber, BigDecimal amount, String comment) {
        logger.info("Crediting balance for account: " + accountNumber + ", amount: " + amount);
        
        Optional<Balance> balanceOpt = balanceRepository.findByAccountNumber(accountNumber);
        if (balanceOpt.isEmpty()) {
            throw new RuntimeException("Balance not found for account: " + accountNumber);
        }
        
        Balance balance = balanceOpt.get();
        
        balance.setCurrentBalance(balance.getCurrentBalance().add(amount));
        if (balance.getAvailableBalance() != null) {
            balance.setAvailableBalance(balance.getAvailableBalance().add(amount));
        }
        
        if (comment != null && !comment.trim().isEmpty()) {
            String existingComment = balance.getComment();
            String newComment = existingComment != null ? existingComment + "; " + comment : comment;
            balance.setComment(newComment);
        }
        
        balance.setUpdatedAt(LocalDateTime.now());
        Balance savedBalance = balanceRepository.save(balance);
        
        // Also update the account balance for consistency
        updateAccountBalance(accountNumber, savedBalance.getCurrentBalance());
        
        logger.info("Balance credited successfully for account: " + accountNumber);
        return convertToDto(savedBalance);
    }
    
    public BalanceDto holdBalance(String accountNumber, BigDecimal amount, String comment) {
        logger.info("Placing hold on balance for account: " + accountNumber + ", amount: " + amount);
        
        Optional<Balance> balanceOpt = balanceRepository.findByAccountNumber(accountNumber);
        if (balanceOpt.isEmpty()) {
            throw new RuntimeException("Balance not found for account: " + accountNumber);
        }
        
        Balance balance = balanceOpt.get();
        
        if (balance.getAvailableBalance() == null) {
            balance.setAvailableBalance(balance.getCurrentBalance());
        }
        
        if (balance.getAvailableBalance().compareTo(amount) < 0) {
            throw new RuntimeException("Insufficient available balance for hold operation");
        }
        
        balance.setAvailableBalance(balance.getAvailableBalance().subtract(amount));
        
        if (comment != null && !comment.trim().isEmpty()) {
            String existingComment = balance.getComment();
            String newComment = existingComment != null ? existingComment + "; HOLD: " + comment : "HOLD: " + comment;
            balance.setComment(newComment);
        }
        
        balance.setUpdatedAt(LocalDateTime.now());
        Balance savedBalance = balanceRepository.save(balance);
        
        logger.info("Balance hold placed successfully for account: " + accountNumber);
        return convertToDto(savedBalance);
    }
    
    public BalanceDto releaseHold(String accountNumber, BigDecimal amount, String comment) {
        logger.info("Releasing hold on balance for account: " + accountNumber + ", amount: " + amount);
        
        Optional<Balance> balanceOpt = balanceRepository.findByAccountNumber(accountNumber);
        if (balanceOpt.isEmpty()) {
            throw new RuntimeException("Balance not found for account: " + accountNumber);
        }
        
        Balance balance = balanceOpt.get();
        
        if (balance.getAvailableBalance() == null) {
            balance.setAvailableBalance(balance.getCurrentBalance());
        }
        
        BigDecimal newAvailableBalance = balance.getAvailableBalance().add(amount);
        if (newAvailableBalance.compareTo(balance.getCurrentBalance()) > 0) {
            newAvailableBalance = balance.getCurrentBalance();
        }
        
        balance.setAvailableBalance(newAvailableBalance);
        
        if (comment != null && !comment.trim().isEmpty()) {
            String existingComment = balance.getComment();
            String newComment = existingComment != null ? existingComment + "; RELEASE: " + comment : "RELEASE: " + comment;
            balance.setComment(newComment);
        }
        
        balance.setUpdatedAt(LocalDateTime.now());
        Balance savedBalance = balanceRepository.save(balance);
        
        logger.info("Balance hold released successfully for account: " + accountNumber);
        return convertToDto(savedBalance);
    }
    
    // Helper methods
    
    private void updateAccountBalance(String accountNumber, BigDecimal balance) {
        Optional<Account> accountOpt = accountRepository.findByAccountNumber(accountNumber);
        if (accountOpt.isPresent()) {
            Account account = accountOpt.get();
            account.setBalance(balance);
            accountRepository.save(account);
        }
    }
    
    private BalanceDto convertToDto(Balance balance) {
        BalanceDto dto = new BalanceDto();
        dto.setId(balance.getId());
        dto.setAccountNumber(balance.getAccountNumber());
        dto.setAccountName(balance.getAccountName());
        dto.setCurrentBalance(balance.getCurrentBalance());
        dto.setAvailableBalance(balance.getAvailableBalance());
        dto.setCurrency(balance.getCurrency());
        dto.setStatus(balance.getStatus());
        dto.setComment(balance.getComment());
        dto.setCreatedAt(balance.getCreatedAt());
        dto.setUpdatedAt(balance.getUpdatedAt());
        
        // Format last updated for display
        if (balance.getUpdatedAt() != null) {
            dto.setLastUpdated(balance.getUpdatedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        }
        
        return dto;
    }
    
    private Balance convertToEntity(BalanceDto dto) {
        Balance balance = new Balance();
        balance.setAccountNumber(dto.getAccountNumber());
        balance.setAccountName(dto.getAccountName());
        balance.setCurrentBalance(dto.getCurrentBalance());
        balance.setAvailableBalance(dto.getAvailableBalance() != null ? dto.getAvailableBalance() : dto.getCurrentBalance());
        balance.setCurrency(dto.getCurrency() != null ? dto.getCurrency() : "USD");
        balance.setStatus(dto.getStatus() != null ? dto.getStatus() : "ACTIVE");
        balance.setComment(dto.getComment());
        return balance;
    }
}
