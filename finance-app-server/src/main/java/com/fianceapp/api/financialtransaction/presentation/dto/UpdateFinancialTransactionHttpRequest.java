package com.fianceapp.api.financialtransaction.presentation.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonSetter;
import com.fianceapp.api.financialtransaction.domain.model.TransactionType;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
public class UpdateFinancialTransactionHttpRequest {
    private LocalDate transactionDate;
    private TransactionType transactionType;
    private BigDecimal amount;
    private Boolean isEssential;
    private String description;

    @JsonIgnore
    private boolean transactionDateProvided;

    @JsonIgnore
    private boolean transactionTypeProvided;

    @JsonIgnore
    private boolean amountProvided;

    @JsonIgnore
    private boolean essentialProvided;

    @JsonIgnore
    private boolean descriptionProvided;

    @JsonSetter("transactionDate")
    public void setTransactionDate(LocalDate transactionDate) {
        this.transactionDate = transactionDate;
        this.transactionDateProvided = true;
    }

    @JsonSetter("transactionType")
    public void setTransactionType(TransactionType transactionType) {
        this.transactionType = transactionType;
        this.transactionTypeProvided = true;
    }

    @JsonSetter("amount")
    public void setAmount(BigDecimal amount) {
        this.amount = amount;
        this.amountProvided = true;
    }

    @JsonSetter("isEssential")
    public void setIsEssential(Boolean isEssential) {
        this.isEssential = isEssential;
        this.essentialProvided = true;
    }

    @JsonSetter("description")
    public void setDescription(String description) {
        this.description = description;
        this.descriptionProvided = true;
    }
}
