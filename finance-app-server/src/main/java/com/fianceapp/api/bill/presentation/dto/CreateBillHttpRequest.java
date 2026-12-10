package com.fianceapp.api.bill.presentation.dto;

import com.fianceapp.api.bill.domain.model.PaymentStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
public class CreateBillHttpRequest {
    @NotBlank(message = "Tên khoản phải thanh toán không được để trống")
    private String billName;

    @NotNull(message = "Số tiền phải thanh toán không được để trống")
    @DecimalMin(value = "0", inclusive = false, message = "Số tiền phải thanh toán phải lớn hơn 0")
    private BigDecimal amountDue;

    @NotNull(message = "Ngày đến hạn không được để trống")
    private LocalDate dueDate;

    @NotNull(message = "Trạng thái thanh toán không được để trống")
    private PaymentStatus paymentStatus = PaymentStatus.UNKNOWN;

    private LocalDate fullyPaidAt;
}
