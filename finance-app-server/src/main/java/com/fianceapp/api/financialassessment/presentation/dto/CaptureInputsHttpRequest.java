package com.fianceapp.api.financialassessment.presentation.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record CaptureInputsHttpRequest(
        @NotNull(message = "Cần chỉ định đã khai báo đủ hóa đơn hay chưa") Boolean confirmBillsComplete,
        @NotNull(message = "Cần gửi inputRevision của bản xem trước")
        @Pattern(regexp = "[a-f0-9]{64}", message = "inputRevision phải gồm 64 ký tự hex viết thường")
        String inputRevision) {
}
