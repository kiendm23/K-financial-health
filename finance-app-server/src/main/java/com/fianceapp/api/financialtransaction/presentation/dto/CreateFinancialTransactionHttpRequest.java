package com.fianceapp.api.financialtransaction.presentation.dto;

import com.fianceapp.api.financialtransaction.domain.model.TransactionType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
public class CreateFinancialTransactionHttpRequest {
    @NotNull(message = "Ngày giao dịch không được để trống")
    private LocalDate transactionDate;

    @NotNull(message = "Loại giao dịch không được để trống")
    private TransactionType transactionType;

    @NotNull(message = "Số tiền không được để trống")
    @DecimalMin(value = "0", inclusive = false, message = "Số tiền phải lớn hơn 0")
    private BigDecimal amount;
    private Boolean isEssential;
    private String description;
}
