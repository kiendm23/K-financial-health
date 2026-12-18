package com.fianceapp.api.financialassessment.presentation.dto;

import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public record SaveReserveHttpRequest(
        @NotNull(message = "Số dư dự phòng không được để trống") BigDecimal availableReserveAmount,
        @NotNull(message = "Ngày xác định số dư không được để trống") LocalDate balanceAsOfDate) {
}
