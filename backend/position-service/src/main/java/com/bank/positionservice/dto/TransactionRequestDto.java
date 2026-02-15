// dto/TransactionDto.java
package com.bank.positionservice.dto;

import java.math.BigDecimal;

public class TransactionRequestDto {
    private String senderAccount;
    private String receiverAccount;
    private BigDecimal amount;
    private String type; // TRANSFER, DEPOSIT, WITHDRAWAL
    private String description;

    // Constructors
    public TransactionRequestDto() {}

    public TransactionRequestDto(String senderAccount, String receiverAccount, BigDecimal amount, String type, String description) {
        this.senderAccount = senderAccount;
        this.receiverAccount = receiverAccount;
        this.amount = amount;
        this.type = type;
        this.description = description;
    }

    // Getters and Setters
    public String getSenderAccount() {
        return senderAccount;
    }

    public void setSenderAccount(String senderAccount) {
        this.senderAccount = senderAccount;
    }

    public String getReceiverAccount() {
        return receiverAccount;
    }

    public void setReceiverAccount(String receiverAccount) {
        this.receiverAccount = receiverAccount;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
