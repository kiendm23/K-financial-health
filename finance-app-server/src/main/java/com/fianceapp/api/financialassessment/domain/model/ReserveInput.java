package com.fianceapp.api.financialassessment.domain.model;

import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
public final class ReserveInput {
    private final Long assessmentId;
    private final BigDecimal availableReserveAmount;
    private final LocalDate balanceAsOfDate;
    private final ReserveDataStatus dataStatus;

    public ReserveInput(Long assessmentId, BigDecimal availableReserveAmount,
                        LocalDate balanceAsOfDate, ReserveDataStatus dataStatus) {
        if (assessmentId == null || assessmentId <= 0) {
            throw new IllegalArgumentException("ID kỳ đánh giá phải lớn hơn 0");
        }
        if (dataStatus == null) {
            throw new IllegalArgumentException("Trạng thái dữ liệu dự phòng không được để trống");
        }
        if (dataStatus == ReserveDataStatus.CONFIRMED) {
            if (availableReserveAmount == null) {
                throw new IllegalArgumentException("Cần nhập số dư dự phòng để xác nhận");
            }
            if (balanceAsOfDate == null) {
                throw new IllegalArgumentException("Cần nhập ngày xác định số dư dự phòng để xác nhận");
            }
        }
        if (balanceAsOfDate != null && (balanceAsOfDate.getYear() < 1000 || balanceAsOfDate.getYear() > 9999)) {
            throw new IllegalArgumentException("Ngày xác định số dư phải thuộc khoảng 1000-01-01 đến 9999-12-31");
        }
        this.assessmentId = assessmentId;
        this.availableReserveAmount = normalizeAmount(availableReserveAmount);
        this.balanceAsOfDate = balanceAsOfDate;
        this.dataStatus = dataStatus;
    }

    public boolean isConfirmed() {
        return dataStatus == ReserveDataStatus.CONFIRMED;
    }

    private static BigDecimal normalizeAmount(BigDecimal amount) {
        if (amount == null) {
            return null;
        }
        if (amount.signum() < 0) {
            throw new IllegalArgumentException("Số dư dự phòng không được âm");
        }
        BigDecimal normalized = amount.stripTrailingZeros();
        if ((long) normalized.precision() - normalized.scale() > 17 || normalized.scale() > 2) {
            throw new IllegalArgumentException("Số dư dự phòng chỉ được có tối đa 17 chữ số phần nguyên và 2 chữ số thập phân");
        }
        return normalized.setScale(2);
    }
}
