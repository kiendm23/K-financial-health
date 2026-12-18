package com.fianceapp.api.financialassessment.presentation.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record ConfirmMonthHttpRequest(
        @NotNull(message = "Cần chỉ định trạng thái xác nhận") Boolean confirmed,
        @DecimalMin("0") @Digits(integer = 17, fraction = 2) BigDecimal incomeAmount,
        @DecimalMin("0") @Digits(integer = 17, fraction = 2) BigDecimal expenseAmount,
        @DecimalMin("0") @Digits(integer = 17, fraction = 2) BigDecimal essentialExpenseAmount) {
}
