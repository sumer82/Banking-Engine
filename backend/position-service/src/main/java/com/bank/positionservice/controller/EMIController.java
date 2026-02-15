package com.bank.positionservice.controller;

import com.bank.positionservice.dto.LoanEMIDto;
import com.bank.positionservice.dto.LoanSummaryDto;
import com.bank.positionservice.service.EMIService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

@RestController
@RequestMapping("/api/position/emis")
public class EMIController {
    
    private static final Logger logger = Logger.getLogger(EMIController.class.getName());
    
    private final EMIService emiService;
    
    @Autowired
    public EMIController(EMIService emiService) {
        this.emiService = emiService;
    }
    
    /**
     * Get all loans for a specific account with EMI summaries
     */
    @GetMapping("/account/{accountNumber}")
    public ResponseEntity<List<LoanSummaryDto>> getLoansForAccount(@PathVariable String accountNumber) {
        try {
            logger.info("Fetching loans for account: " + accountNumber);
            List<LoanSummaryDto> loans = emiService.getLoanSummariesForAccount(accountNumber);
            return ResponseEntity.ok(loans);
        } catch (Exception e) {
            logger.severe("Error fetching loans for account " + accountNumber + ": " + e.getMessage());
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * Get loan summary with EMI statistics
     */
    @GetMapping("/{loanId}/summary")
    public ResponseEntity<LoanSummaryDto> getLoanSummary(@PathVariable Long loanId) {
        try {
            logger.info("Fetching loan summary for loan ID: " + loanId);
            LoanSummaryDto summary = emiService.getLoanSummary(loanId);
            return ResponseEntity.ok(summary);
        } catch (RuntimeException e) {
            logger.warning("Loan not found: " + loanId);
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            logger.severe("Error fetching loan summary for loan " + loanId + ": " + e.getMessage());
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * Get all EMIs for a specific loan
     */
    @GetMapping("/{loanId}/emis")
    public ResponseEntity<List<LoanEMIDto>> getEMIsForLoan(@PathVariable Long loanId) {
        try {
            logger.info("Fetching EMIs for loan ID: " + loanId);
            List<LoanEMIDto> emis = emiService.getEMIsForLoan(loanId);
            return ResponseEntity.ok(emis);
        } catch (Exception e) {
            logger.severe("Error fetching EMIs for loan " + loanId + ": " + e.getMessage());
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * Get all EMIs for a specific account
     */
    @GetMapping("/account/{accountNumber}/emis")
    public ResponseEntity<List<LoanEMIDto>> getEMIsForAccount(@PathVariable String accountNumber) {
        try {
            logger.info("Fetching EMIs for account: " + accountNumber);
            List<LoanEMIDto> emis = emiService.getEMIsForAccount(accountNumber);
            return ResponseEntity.ok(emis);
        } catch (Exception e) {
            logger.severe("Error fetching EMIs for account " + accountNumber + ": " + e.getMessage());
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * Pay an EMI
     */
    @PostMapping("/emis/{emiId}/pay")
    public ResponseEntity<LoanEMIDto> payEMI(
            @PathVariable Long emiId,
            @RequestBody(required = false) Map<String, String> requestBody,
            @RequestHeader(value = "X-User-ID", defaultValue = "system") String userId) {
        try {
            logger.info("Processing EMI payment for EMI ID: " + emiId + " by user: " + userId);
            
            String remarks = "";
            if (requestBody != null && requestBody.containsKey("remarks")) {
                remarks = requestBody.get("remarks");
            }
            
            LoanEMIDto paidEMI = emiService.payEMI(emiId, userId, remarks);
            return ResponseEntity.ok(paidEMI);
        } catch (RuntimeException e) {
            logger.warning("EMI payment failed for EMI " + emiId + ": " + e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            logger.severe("Error processing EMI payment for EMI " + emiId + ": " + e.getMessage());
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * Get EMIs due in next N days
     */
    @GetMapping("/emis/due")
    public ResponseEntity<List<LoanEMIDto>> getEMIsDueInDays(
            @RequestParam(defaultValue = "7") int days) {
        try {
            logger.info("Fetching EMIs due in next " + days + " days");
            List<LoanEMIDto> emis = emiService.getEMIsDueInDays(days);
            return ResponseEntity.ok(emis);
        } catch (Exception e) {
            logger.severe("Error fetching due EMIs: " + e.getMessage());
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * Update overdue EMIs (Admin only)
     */
    @PostMapping("/emis/update-overdue")
    public ResponseEntity<String> updateOverdueEMIs(
            @RequestHeader(value = "X-User-ID", defaultValue = "system") String userId) {
        try {
            logger.info("Updating overdue EMIs by user: " + userId);
            emiService.updateOverdueEMIs();
            return ResponseEntity.ok("Overdue EMIs updated successfully");
        } catch (Exception e) {
            logger.severe("Error updating overdue EMIs: " + e.getMessage());
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * Generate EMIs for a loan manually (Admin only)
     */
    @PostMapping("/{loanId}/generate-emis")
    public ResponseEntity<String> generateEMIsForLoan(
            @PathVariable Long loanId,
            @RequestHeader(value = "X-User-ID", defaultValue = "system") String userId) {
        try {
            logger.info("Manually generating EMIs for loan ID: " + loanId + " by user: " + userId);
            emiService.generateEMIsForLoan(loanId, userId);
            return ResponseEntity.ok("EMIs generated successfully for loan ID: " + loanId);
        } catch (RuntimeException e) {
            logger.warning("Failed to generate EMIs for loan " + loanId + ": " + e.getMessage());
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            logger.severe("Error generating EMIs for loan " + loanId + ": " + e.getMessage());
            return ResponseEntity.internalServerError().build();
        }
    }
} 