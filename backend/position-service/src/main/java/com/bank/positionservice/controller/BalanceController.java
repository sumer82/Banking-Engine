package com.bank.positionservice.controller;

import com.bank.positionservice.dto.BalanceDto;
import com.bank.positionservice.service.BalanceService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.logging.Logger;

@RestController
@RequestMapping("/api/position/balances")
public class BalanceController {
    
    private static final Logger logger = Logger.getLogger(BalanceController.class.getName());
    
    private final BalanceService balanceService;
    
    public BalanceController(BalanceService balanceService) {
        this.balanceService = balanceService;
    }
    
    // Basic CRUD operations
    
    @GetMapping
    public ResponseEntity<List<BalanceDto>> getAllBalances() {
        logger.info("GET /balances - Fetching all balances");
        try {
            List<BalanceDto> balances = balanceService.getAllBalances();
            return ResponseEntity.ok(balances);
        } catch (Exception e) {
            logger.severe("Error fetching all balances: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<BalanceDto> getBalanceById(@PathVariable Long id) {
        logger.info("GET /balances/" + id + " - Fetching balance by ID");
        try {
            Optional<BalanceDto> balance = balanceService.getBalanceById(id);
            return balance.map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
        } catch (Exception e) {
            logger.severe("Error fetching balance by ID " + id + ": " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @GetMapping("/account/{accountNumber}")
    public ResponseEntity<BalanceDto> getBalanceByAccountNumber(@PathVariable String accountNumber) {
        logger.info("GET /balances/account/" + accountNumber + " - Fetching balance by account number");
        try {
            Optional<BalanceDto> balance = balanceService.getBalanceByAccountNumber(accountNumber);
            return balance.map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
        } catch (Exception e) {
            logger.severe("Error fetching balance for account " + accountNumber + ": " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @GetMapping("/account-number/{accountNumber}")
    public ResponseEntity<List<BalanceDto>> getBalancesByAccount(@PathVariable String accountNumber) {
        logger.info("GET /balances/account-number/" + accountNumber + " - Fetching balances by account number");
        try {
            Optional<BalanceDto> balance = balanceService.getBalanceByAccountNumber(accountNumber);
            if (balance.isPresent()) {
                return ResponseEntity.ok(List.of(balance.get()));
            } else {
                return ResponseEntity.ok(List.of());
            }
        } catch (Exception e) {
            logger.severe("Error fetching balances for account " + accountNumber + ": " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @PostMapping
    public ResponseEntity<BalanceDto> createBalance(@Valid @RequestBody BalanceDto balanceDto) {
        logger.info("POST /balances - Creating new balance for account: " + balanceDto.getAccountNumber());
        try {
            BalanceDto createdBalance = balanceService.createBalance(balanceDto);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdBalance);
        } catch (RuntimeException e) {
            logger.warning("Error creating balance: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        } catch (Exception e) {
            logger.severe("Error creating balance: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<BalanceDto> updateBalance(@PathVariable Long id, @Valid @RequestBody BalanceDto balanceDto) {
        logger.info("PUT /balances/" + id + " - Updating balance");
        try {
            BalanceDto updatedBalance = balanceService.updateBalance(id, balanceDto);
            return ResponseEntity.ok(updatedBalance);
        } catch (RuntimeException e) {
            logger.warning("Error updating balance: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        } catch (Exception e) {
            logger.severe("Error updating balance: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBalance(@PathVariable Long id) {
        logger.info("DELETE /balances/" + id + " - Deleting balance");
        try {
            balanceService.deleteBalance(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            logger.warning("Error deleting balance: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        } catch (Exception e) {
            logger.severe("Error deleting balance: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @PatchMapping("/{id}/comment")
    public ResponseEntity<BalanceDto> addComment(@PathVariable Long id, @RequestBody Map<String, String> request) {
        logger.info("PATCH /balances/" + id + "/comment - Adding comment to balance");
        try {
            String comment = request.get("comment");
            if (comment == null || comment.trim().isEmpty()) {
                return ResponseEntity.badRequest().build();
            }
            BalanceDto updatedBalance = balanceService.addComment(id, comment);
            return ResponseEntity.ok(updatedBalance);
        } catch (RuntimeException e) {
            logger.warning("Error adding comment to balance: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        } catch (Exception e) {
            logger.severe("Error adding comment to balance: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    // Query operations
    
    @GetMapping("/status/{status}")
    public ResponseEntity<List<BalanceDto>> getBalancesByStatus(@PathVariable String status) {
        logger.info("GET /balances/status/" + status + " - Fetching balances by status");
        try {
            List<BalanceDto> balances = balanceService.getBalancesByStatus(status);
            return ResponseEntity.ok(balances);
        } catch (Exception e) {
            logger.severe("Error fetching balances by status: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @GetMapping("/currency/{currency}")
    public ResponseEntity<List<BalanceDto>> getBalancesByCurrency(@PathVariable String currency) {
        logger.info("GET /balances/currency/" + currency + " - Fetching balances by currency");
        try {
            List<BalanceDto> balances = balanceService.getBalancesByCurrency(currency);
            return ResponseEntity.ok(balances);
        } catch (Exception e) {
            logger.severe("Error fetching balances by currency: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @GetMapping("/range")
    public ResponseEntity<List<BalanceDto>> getBalancesByRange(
            @RequestParam BigDecimal minBalance,
            @RequestParam BigDecimal maxBalance) {
        logger.info("GET /balances/range - Fetching balances in range: " + minBalance + " to " + maxBalance);
        try {
            List<BalanceDto> balances = balanceService.getBalancesByRange(minBalance, maxBalance);
            return ResponseEntity.ok(balances);
        } catch (Exception e) {
            logger.severe("Error fetching balances by range: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @GetMapping("/search")
    public ResponseEntity<List<BalanceDto>> searchBalancesByAccountName(@RequestParam String accountName) {
        logger.info("GET /balances/search - Searching balances by account name: " + accountName);
        try {
            List<BalanceDto> balances = balanceService.searchBalancesByAccountName(accountName);
            return ResponseEntity.ok(balances);
        } catch (Exception e) {
            logger.severe("Error searching balances by account name: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @GetMapping("/top")
    public ResponseEntity<List<BalanceDto>> getTopBalances() {
        logger.info("GET /balances/top - Fetching top balances");
        try {
            List<BalanceDto> balances = balanceService.getTopBalances();
            return ResponseEntity.ok(balances);
        } catch (Exception e) {
            logger.severe("Error fetching top balances: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @GetMapping("/holds")
    public ResponseEntity<List<BalanceDto>> getBalancesWithHolds() {
        logger.info("GET /balances/holds - Fetching balances with holds");
        try {
            List<BalanceDto> balances = balanceService.getBalancesWithHolds();
            return ResponseEntity.ok(balances);
        } catch (Exception e) {
            logger.severe("Error fetching balances with holds: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    // Balance operations
    
    @PostMapping("/debit")
    public ResponseEntity<BalanceDto> debitBalance(@RequestBody Map<String, Object> request) {
        logger.info("POST /balances/debit - Debiting balance");
        try {
            String accountNumber = (String) request.get("accountNumber");
            BigDecimal amount = new BigDecimal(request.get("amount").toString());
            String comment = (String) request.get("comment");
            
            BalanceDto updatedBalance = balanceService.debitBalance(accountNumber, amount, comment);
            return ResponseEntity.ok(updatedBalance);
        } catch (RuntimeException e) {
            logger.warning("Error debiting balance: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        } catch (Exception e) {
            logger.severe("Error debiting balance: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @PostMapping("/credit")
    public ResponseEntity<BalanceDto> creditBalance(@RequestBody Map<String, Object> request) {
        logger.info("POST /balances/credit - Crediting balance");
        try {
            String accountNumber = (String) request.get("accountNumber");
            BigDecimal amount = new BigDecimal(request.get("amount").toString());
            String comment = (String) request.get("comment");
            
            BalanceDto updatedBalance = balanceService.creditBalance(accountNumber, amount, comment);
            return ResponseEntity.ok(updatedBalance);
        } catch (RuntimeException e) {
            logger.warning("Error crediting balance: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        } catch (Exception e) {
            logger.severe("Error crediting balance: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @PostMapping("/hold")
    public ResponseEntity<BalanceDto> holdBalance(@RequestBody Map<String, Object> request) {
        logger.info("POST /balances/hold - Placing hold on balance");
        try {
            String accountNumber = (String) request.get("accountNumber");
            BigDecimal amount = new BigDecimal(request.get("amount").toString());
            String comment = (String) request.get("comment");
            
            BalanceDto updatedBalance = balanceService.holdBalance(accountNumber, amount, comment);
            return ResponseEntity.ok(updatedBalance);
        } catch (RuntimeException e) {
            logger.warning("Error placing hold on balance: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        } catch (Exception e) {
            logger.severe("Error placing hold on balance: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @PostMapping("/release-hold")
    public ResponseEntity<BalanceDto> releaseHold(@RequestBody Map<String, Object> request) {
        logger.info("POST /balances/release-hold - Releasing hold on balance");
        try {
            String accountNumber = (String) request.get("accountNumber");
            BigDecimal amount = new BigDecimal(request.get("amount").toString());
            String comment = (String) request.get("comment");
            
            BalanceDto updatedBalance = balanceService.releaseHold(accountNumber, amount, comment);
            return ResponseEntity.ok(updatedBalance);
        } catch (RuntimeException e) {
            logger.warning("Error releasing hold on balance: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        } catch (Exception e) {
            logger.severe("Error releasing hold on balance: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    // Statistics endpoints
    
    @GetMapping("/stats/total")
    public ResponseEntity<Map<String, Object>> getTotalActiveBalance() {
        logger.info("GET /balances/stats/total - Getting total active balance");
        try {
            BigDecimal total = balanceService.getTotalActiveBalance();
            return ResponseEntity.ok(Map.of("totalActiveBalance", total));
        } catch (Exception e) {
            logger.severe("Error getting total active balance: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @GetMapping("/stats/average")
    public ResponseEntity<Map<String, Object>> getAverageActiveBalance() {
        logger.info("GET /balances/stats/average - Getting average active balance");
        try {
            BigDecimal average = balanceService.getAverageActiveBalance();
            return ResponseEntity.ok(Map.of("averageActiveBalance", average));
        } catch (Exception e) {
            logger.severe("Error getting average active balance: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @GetMapping("/stats/count/{status}")
    public ResponseEntity<Map<String, Object>> getBalanceCountByStatus(@PathVariable String status) {
        logger.info("GET /balances/stats/count/" + status + " - Getting balance count by status");
        try {
            long count = balanceService.getBalanceCountByStatus(status);
            return ResponseEntity.ok(Map.of("status", status, "count", count));
        } catch (Exception e) {
            logger.severe("Error getting balance count by status: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
} 