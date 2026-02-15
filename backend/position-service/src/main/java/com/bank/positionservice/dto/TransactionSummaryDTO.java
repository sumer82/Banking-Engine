package com.bank.positionservice.dto;


import java.math.BigDecimal;

public class TransactionSummaryDTO {
    private String period;
    private BigDecimal income;
    private BigDecimal expense;

    public TransactionSummaryDTO() {}

    public TransactionSummaryDTO(String period, BigDecimal income, BigDecimal expense) {
        this.period = period;
        this.income = income;
        this.expense = expense;
    }

    public String getPeriod() {
        return period;
    }

    public void setPeriod(String period) {
        this.period = period;
    }

    public BigDecimal getIncome() {
        return income;
    }

    public void setIncome(BigDecimal income) {
        this.income = income;
    }

    public BigDecimal getExpense() {
        return expense;
    }

    public void setExpense(BigDecimal expense) {
        this.expense = expense;
    }
}
