package com.bank.positionservice.dto;

import com.bank.positionservice.entity.LoanApproval;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

public class LoanApprovalDto {
    
    private Long id;
    
    @NotNull(message = "Loan request ID is required")
    private Long loanRequestId;
    
    @NotNull(message = "Approval status is required")
    private LoanApproval.ApprovalStatus status;
    
    private String approvedBy;
    
    @Size(max = 1000, message = "Comment cannot exceed 1000 characters")
    private String comment;
    
    private LocalDateTime approvedAt;

    // Constructors
    public LoanApprovalDto() {}

    public LoanApprovalDto(Long loanRequestId, LoanApproval.ApprovalStatus status, String comment) {
        this.loanRequestId = loanRequestId;
        this.status = status;
        this.comment = comment;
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

    public LoanApproval.ApprovalStatus getStatus() {
        return status;
    }

    public void setStatus(LoanApproval.ApprovalStatus status) {
        this.status = status;
    }

    public String getApprovedBy() {
        return approvedBy;
    }

    public void setApprovedBy(String approvedBy) {
        this.approvedBy = approvedBy;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public LocalDateTime getApprovedAt() {
        return approvedAt;
    }

    public void setApprovedAt(LocalDateTime approvedAt) {
        this.approvedAt = approvedAt;
    }
} 