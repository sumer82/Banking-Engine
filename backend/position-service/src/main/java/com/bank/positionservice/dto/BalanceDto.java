package com.bank.positionservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class BalanceDto {
    
    private Long id;
    
    @NotBlank(message = "Account number is required")
    private String accountNumber;
    
    private String accountName;
    
    @NotNull(message = "Balance is required")
    @DecimalMin(value = "0.0", inclusive = true, message = "Balance must be non-negative")
    @Digits(integer = 17, fraction = 2, message = "Balance must have at most 2 decimal places")
    private BigDecimal currentBalance;
    
    @DecimalMin(value = "0.0", inclusive = true, message = "Available balance must be non-negative")
    @Digits(integer = 17, fraction = 2, message = "Available balance must have at most 2 decimal places")
    private BigDecimal availableBalance;
    
    private String currency = "USD";
    
    private String status = "ACTIVE";
    
    private String comment;
    
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
    
    private String lastUpdated;

    // Constructors
    public BalanceDto() {}

    public BalanceDto(String accountNumber, BigDecimal currentBalance) {
        this.accountNumber = accountNumber;
        this.currentBalance = currentBalance;
        this.availableBalance = currentBalance;
    }

    public BalanceDto(String accountNumber, String accountName, BigDecimal currentBalance, 
                      BigDecimal availableBalance, String currency, String status) {
        this.accountNumber = accountNumber;
        this.accountName = accountName;
        this.currentBalance = currentBalance;
        this.availableBalance = availableBalance;
        this.currency = currency;
        this.status = status;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    public String getAccountName() {
        return accountName;
    }

    public void setAccountName(String accountName) {
        this.accountName = accountName;
    }

    public BigDecimal getCurrentBalance() {
        return currentBalance;
    }

    public void setCurrentBalance(BigDecimal currentBalance) {
        this.currentBalance = currentBalance;
    }

    public BigDecimal getAvailableBalance() {
        return availableBalance;
    }

    public void setAvailableBalance(BigDecimal availableBalance) {
        this.availableBalance = availableBalance;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(String lastUpdated) {
        this.lastUpdated = lastUpdated;
    }
} 