package com.fianceapp.api.bill.presentation.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonSetter;
import com.fianceapp.api.bill.domain.model.PaymentStatus;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
public class UpdateBillHttpRequest {
    private String billName;
    private BigDecimal amountDue;
    private LocalDate dueDate;
    private PaymentStatus paymentStatus;
    private LocalDate fullyPaidAt;

    @JsonIgnore
    private boolean billNameProvided;

    @JsonIgnore
    private boolean amountDueProvided;

    @JsonIgnore
    private boolean dueDateProvided;

    @JsonIgnore
    private boolean paymentStatusProvided;

    @JsonIgnore
    private boolean fullyPaidAtProvided;

    @JsonSetter("billName")
    public void setBillName(String billName) {
        this.billName = billName;
        this.billNameProvided = true;
    }

    @JsonSetter("amountDue")
    public void setAmountDue(BigDecimal amountDue) {
        this.amountDue = amountDue;
        this.amountDueProvided = true;
    }

    @JsonSetter("dueDate")
    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
        this.dueDateProvided = true;
    }

    @JsonSetter("paymentStatus")
    public void setPaymentStatus(PaymentStatus paymentStatus) {
        this.paymentStatus = paymentStatus;
        this.paymentStatusProvided = true;
    }

    @JsonSetter("fullyPaidAt")
    public void setFullyPaidAt(LocalDate fullyPaidAt) {
        this.fullyPaidAt = fullyPaidAt;
        this.fullyPaidAtProvided = true;
    }
}
