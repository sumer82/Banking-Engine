package com.bank.positionservice.dto;

import com.bank.positionservice.entity.LoanRequest.LoanStatus;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class LoanSummaryDto {
    
    private Long id;
    private String accountNumber;
    private String accountHolderName;
    private BigDecimal amount;
    private BigDecimal interestRate;
    private Integer durationYears;
    private String reason;
    private LoanStatus status;
    private BigDecimal totalPayable;
    
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate disbursedDate;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
    
    // EMI Statistics
    private Integer totalEMIs;
    private Integer pendingEMICount;
    private Integer paidEMICount;
    private Integer overdueEMICount;
    
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate lastEMIPaidDate;
    
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate nextEMIDueDate;
    
    private BigDecimal totalAmountPaid;
    private BigDecimal amountRemaining;
    private BigDecimal monthlyEMIAmount;
    private Double completionPercentage;
    
    // EMI List (optional, for detailed view)
    private List<LoanEMIDto> emis;
    
    // Constructors
    public LoanSummaryDto() {}
    
    public LoanSummaryDto(Long id, String accountNumber, BigDecimal amount, BigDecimal interestRate,
                         Integer durationYears, String reason, LoanStatus status, BigDecimal totalPayable,
                         LocalDate disbursedDate, LocalDateTime createdAt) {
        this.id = id;
        this.accountNumber = accountNumber;
        this.amount = amount;
        this.interestRate = interestRate;
        this.durationYears = durationYears;
        this.reason = reason;
        this.status = status;
        this.totalPayable = totalPayable;
        this.disbursedDate = disbursedDate;
        this.createdAt = createdAt;
        
        // Calculate total EMIs
        this.totalEMIs = durationYears * 12;
        
        // Calculate monthly EMI amount
        if (totalPayable != null && totalEMIs != null && totalEMIs > 0) {
            this.monthlyEMIAmount = totalPayable.divide(BigDecimal.valueOf(totalEMIs), 2, BigDecimal.ROUND_HALF_UP);
        }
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
    
    public String getAccountHolderName() {
        return accountHolderName;
    }
    
    public void setAccountHolderName(String accountHolderName) {
        this.accountHolderName = accountHolderName;
    }
    
    public BigDecimal getAmount() {
        return amount;
    }
    
    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
    
    public BigDecimal getInterestRate() {
        return interestRate;
    }
    
    public void setInterestRate(BigDecimal interestRate) {
        this.interestRate = interestRate;
    }
    
    public Integer getDurationYears() {
        return durationYears;
    }
    
    public void setDurationYears(Integer durationYears) {
        this.durationYears = durationYears;
        // Recalculate total EMIs when duration changes
        this.totalEMIs = durationYears * 12;
        if (this.totalPayable != null && this.totalEMIs > 0) {
            this.monthlyEMIAmount = this.totalPayable.divide(BigDecimal.valueOf(this.totalEMIs), 2, BigDecimal.ROUND_HALF_UP);
        }
    }
    
    public String getReason() {
        return reason;
    }
    
    public void setReason(String reason) {
        this.reason = reason;
    }
    
    public LoanStatus getStatus() {
        return status;
    }
    
    public void setStatus(LoanStatus status) {
        this.status = status;
    }
    
    public BigDecimal getTotalPayable() {
        return totalPayable;
    }
    
    public void setTotalPayable(BigDecimal totalPayable) {
        this.totalPayable = totalPayable;
        // Recalculate monthly EMI when total payable changes
        if (totalPayable != null && this.totalEMIs != null && this.totalEMIs > 0) {
            this.monthlyEMIAmount = totalPayable.divide(BigDecimal.valueOf(this.totalEMIs), 2, BigDecimal.ROUND_HALF_UP);
        }
    }
    
    public LocalDate getDisbursedDate() {
        return disbursedDate;
    }
    
    public void setDisbursedDate(LocalDate disbursedDate) {
        this.disbursedDate = disbursedDate;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public Integer getTotalEMIs() {
        return totalEMIs;
    }
    
    public void setTotalEMIs(Integer totalEMIs) {
        this.totalEMIs = totalEMIs;
    }
    
    public Integer getPendingEMICount() {
        return pendingEMICount;
    }
    
    public void setPendingEMICount(Integer pendingEMICount) {
        this.pendingEMICount = pendingEMICount;
        updateCompletionPercentage();
    }
    
    public Integer getPaidEMICount() {
        return paidEMICount;
    }
    
    public void setPaidEMICount(Integer paidEMICount) {
        this.paidEMICount = paidEMICount;
        updateCompletionPercentage();
    }
    
    public Integer getOverdueEMICount() {
        return overdueEMICount;
    }
    
    public void setOverdueEMICount(Integer overdueEMICount) {
        this.overdueEMICount = overdueEMICount;
    }
    
    public LocalDate getLastEMIPaidDate() {
        return lastEMIPaidDate;
    }
    
    public void setLastEMIPaidDate(LocalDate lastEMIPaidDate) {
        this.lastEMIPaidDate = lastEMIPaidDate;
    }
    
    public LocalDate getNextEMIDueDate() {
        return nextEMIDueDate;
    }
    
    public void setNextEMIDueDate(LocalDate nextEMIDueDate) {
        this.nextEMIDueDate = nextEMIDueDate;
    }
    
    public BigDecimal getTotalAmountPaid() {
        return totalAmountPaid;
    }
    
    public void setTotalAmountPaid(BigDecimal totalAmountPaid) {
        this.totalAmountPaid = totalAmountPaid;
        updateAmountRemaining();
    }
    
    public BigDecimal getAmountRemaining() {
        return amountRemaining;
    }
    
    public void setAmountRemaining(BigDecimal amountRemaining) {
        this.amountRemaining = amountRemaining;
    }
    
    public BigDecimal getMonthlyEMIAmount() {
        return monthlyEMIAmount;
    }
    
    public void setMonthlyEMIAmount(BigDecimal monthlyEMIAmount) {
        this.monthlyEMIAmount = monthlyEMIAmount;
    }
    
    public Double getCompletionPercentage() {
        return completionPercentage;
    }
    
    public void setCompletionPercentage(Double completionPercentage) {
        this.completionPercentage = completionPercentage;
    }
    
    public List<LoanEMIDto> getEmis() {
        return emis;
    }
    
    public void setEmis(List<LoanEMIDto> emis) {
        this.emis = emis;
    }
    
    // Helper methods
    private void updateCompletionPercentage() {
        if (this.totalEMIs != null && this.totalEMIs > 0 && this.paidEMICount != null) {
            this.completionPercentage = (this.paidEMICount.doubleValue() / this.totalEMIs.doubleValue()) * 100.0;
        }
    }
    
    private void updateAmountRemaining() {
        if (this.totalPayable != null && this.totalAmountPaid != null) {
            this.amountRemaining = this.totalPayable.subtract(this.totalAmountPaid);
        }
    }
} 