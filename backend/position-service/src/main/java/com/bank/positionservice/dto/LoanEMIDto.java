package com.bank.positionservice.dto;

import com.bank.positionservice.entity.EMIStatus;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class LoanEMIDto {
    
    private Long id;
    private Long loanRequestId;
    private Integer installmentNo;
    
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate dueDate;
    
    private BigDecimal amount;
    private EMIStatus status;
    
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate paidDate;
    
    private String remarks;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;
    
    private String createdBy;
    private String updatedBy;
    private boolean overdue;
    
    // Constructors
    public LoanEMIDto() {}
    
    public LoanEMIDto(Long id, Long loanRequestId, Integer installmentNo, LocalDate dueDate,
                      BigDecimal amount, EMIStatus status, LocalDate paidDate, String remarks) {
        this.id = id;
        this.loanRequestId = loanRequestId;
        this.installmentNo = installmentNo;
        this.dueDate = dueDate;
        this.amount = amount;
        this.status = status;
        this.paidDate = paidDate;
        this.remarks = remarks;
        this.overdue = status == EMIStatus.PENDING && dueDate != null && dueDate.isBefore(LocalDate.now());
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Long getLoanRequestId() {
        return loanRequestId;
    }
    
    public void setLoanRequestId(Long loanRequestId) {
        this.loanRequestId = loanRequestId;
    }
    
    public Integer getInstallmentNo() {
        return installmentNo;
    }
    
    public void setInstallmentNo(Integer installmentNo) {
        this.installmentNo = installmentNo;
    }
    
    public LocalDate getDueDate() {
        return dueDate;
    }
    
    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
        // Update overdue status when due date changes
        this.overdue = this.status == EMIStatus.PENDING && dueDate != null && dueDate.isBefore(LocalDate.now());
    }
    
    public BigDecimal getAmount() {
        return amount;
    }
    
    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
    
    public EMIStatus getStatus() {
        return status;
    }
    
    public void setStatus(EMIStatus status) {
        this.status = status;
        // Update overdue status when status changes
        this.overdue = status == EMIStatus.PENDING && this.dueDate != null && this.dueDate.isBefore(LocalDate.now());
    }
    
    public LocalDate getPaidDate() {
        return paidDate;
    }
    
    public void setPaidDate(LocalDate paidDate) {
        this.paidDate = paidDate;
    }
    
    public String getRemarks() {
        return remarks;
    }
    
    public void setRemarks(String remarks) {
        this.remarks = remarks;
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
    
    public String getCreatedBy() {
        return createdBy;
    }
    
    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }
    
    public String getUpdatedBy() {
        return updatedBy;
    }
    
    public void setUpdatedBy(String updatedBy) {
        this.updatedBy = updatedBy;
    }
    
    public boolean isOverdue() {
        return overdue;
    }
    
    public void setOverdue(boolean overdue) {
        this.overdue = overdue;
    }
} 