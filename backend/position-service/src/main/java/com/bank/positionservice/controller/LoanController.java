package com.bank.positionservice.controller;

import com.bank.positionservice.dto.LoanApprovalDto;
import com.bank.positionservice.dto.LoanRequestDto;
import com.bank.positionservice.entity.LoanRequest;
import com.bank.positionservice.service.LoanService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/position/loans")
public class LoanController {
    
    private final LoanService loanService;
    
    public LoanController(LoanService loanService) {
        this.loanService = loanService;
    }
    
    @PostMapping("/request")
    public ResponseEntity<LoanRequestDto> createLoanRequest(@Valid @RequestBody LoanRequestDto loanRequestDto) {
        LoanRequestDto createdLoan = loanService.createLoanRequest(loanRequestDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdLoan);
    }
    
    @GetMapping
    public ResponseEntity<List<LoanRequestDto>> getAllLoanRequests() {
        List<LoanRequestDto> loans = loanService.getAllLoanRequests();
        return ResponseEntity.ok(loans);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<LoanRequestDto> getLoanRequestById(@PathVariable Long id) {
        LoanRequestDto loan = loanService.getLoanRequestById(id);
        return ResponseEntity.ok(loan);
    }
    
    @GetMapping("/account/{accountNumber}")
    public ResponseEntity<List<LoanRequestDto>> getLoanRequestsByAccount(@PathVariable String accountNumber) {
        List<LoanRequestDto> loans = loanService.getLoanRequestsByAccount(accountNumber);
        return ResponseEntity.ok(loans);
    }
    
    @GetMapping("/status/{status}")
    public ResponseEntity<List<LoanRequestDto>> getLoanRequestsByStatus(@PathVariable String status) {
        LoanRequest.LoanStatus loanStatus = LoanRequest.LoanStatus.valueOf(status.toUpperCase());
        List<LoanRequestDto> loans = loanService.getLoanRequestsByStatus(loanStatus);
        return ResponseEntity.ok(loans);
    }
    
    @GetMapping("/pending")
    public ResponseEntity<List<LoanRequestDto>> getPendingLoanRequests() {
        List<LoanRequestDto> loans = loanService.getPendingLoanRequests();
        return ResponseEntity.ok(loans);
    }
    
    @GetMapping("/approved")
    public ResponseEntity<List<LoanRequestDto>> getApprovedLoanRequests() {
        List<LoanRequestDto> loans = loanService.getApprovedLoanRequests();
        return ResponseEntity.ok(loans);
    }
    
    @GetMapping("/disbursed")
    public ResponseEntity<List<LoanRequestDto>> getDisbursedLoanRequests() {
        List<LoanRequestDto> loans = loanService.getDisbursedLoanRequests();
        return ResponseEntity.ok(loans);
    }
    
    @PostMapping("/{id}/approve")
    public ResponseEntity<LoanRequestDto> approveLoan(
            @PathVariable Long id, 
            @Valid @RequestBody LoanApprovalDto approvalDto,
            @RequestHeader(value = "X-User-ID", defaultValue = "admin") String approvedBy) {
        approvalDto.setLoanRequestId(id);
        LoanRequestDto approvedLoan = loanService.approveLoan(id, approvalDto, approvedBy);
        return ResponseEntity.ok(approvedLoan);
    }
    
    @PostMapping("/{id}/disburse")
    public ResponseEntity<LoanRequestDto> disburseLoan(
            @PathVariable Long id,
            @RequestHeader(value = "X-User-ID", defaultValue = "admin") String disbursedBy) {
        LoanRequestDto disbursedLoan = loanService.disburseLoan(id, disbursedBy);
        return ResponseEntity.ok(disbursedLoan);
    }
    
    @GetMapping("/{id}/approval")
    public ResponseEntity<LoanApprovalDto> getLoanApproval(@PathVariable Long id) {
        Optional<LoanApprovalDto> approval = loanService.getLoanApproval(id);
        return approval.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}