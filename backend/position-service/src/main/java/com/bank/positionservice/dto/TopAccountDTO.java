package com.bank.positionservice.dto;


import java.math.BigDecimal;

public class TopAccountDTO {
	private Long id;
    private String accountNumber;
    private String accountHolderName;
    private BigDecimal balance;

    public TopAccountDTO(Long id,String accountNumber, String accountHolderName, BigDecimal balance) {
    	this.id=id;
        this.accountNumber = accountNumber;
        this.accountHolderName = accountHolderName;
        this.balance = balance;
    }

    // Getters and setters

    public String getAccountNumber() {
        return accountNumber;
    }

    public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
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

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }
}

