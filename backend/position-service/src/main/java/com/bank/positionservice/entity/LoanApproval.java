package com.bank.positionservice.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "loan_approvals")
public class LoanApproval {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "loan_request_id", nullable = false)
    private Long loanRequestId;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private ApprovalStatus status;
    
    @Column(name = "approved_by", nullable = false)
    private String approvedBy;
    
    @Column(name = "comment", length = 1000)
    private String comment;
    
    @CreationTimestamp
    @Column(name = "approved_at", nullable = false)
    private LocalDateTime approvedAt;
    
    public enum ApprovalStatus {
        APPROVED,
        REJECTED
    }

    // Constructors
    public LoanApproval() {}

    public LoanApproval(Long loanRequestId, ApprovalStatus status, String approvedBy, String comment) {
        this.loanRequestId = loanRequestId;
        this.status = status;
        this.approvedBy = approvedBy;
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

    public ApprovalStatus getStatus() {
        return status;
    }

    public void setStatus(ApprovalStatus status) {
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