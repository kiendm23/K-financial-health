package com.fianceapp.api.bill.domain.model;

import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
public final class Bill {
    private final Long id;
    private final Long userId;
    private final Long importJobId;
    private final String billName;
    private final BigDecimal amountDue;
    private final LocalDate dueDate;
    private final PaymentStatus paymentStatus;
    private final LocalDate fullyPaidAt;
    private final BillSource source;
    private final LocalDateTime createdAt;
    private final LocalDateTime updatedAt;

    public Bill(Long userId, String billName, BigDecimal amountDue, LocalDate dueDate,
                PaymentStatus paymentStatus, LocalDate fullyPaidAt, LocalDateTime createdAt) {
        this(null, userId, null, billName, amountDue, dueDate, paymentStatus, fullyPaidAt,
                BillSource.MANUAL, createdAt, createdAt);
    }

    public Bill(Long id, Long userId, Long importJobId, String billName, BigDecimal amountDue,
                LocalDate dueDate, PaymentStatus paymentStatus, LocalDate fullyPaidAt,
                BillSource source, LocalDateTime createdAt, LocalDateTime updatedAt) {
        if (id != null && id <= 0) {
            throw new IllegalArgumentException("ID khoản phải thanh toán phải lớn hơn 0");
        }
        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("ID người dùng phải lớn hơn 0");
        }
        if (importJobId != null && importJobId <= 0) {
            throw new IllegalArgumentException("ID lần nhập dữ liệu phải lớn hơn 0");
        }
        if (billName == null || billName.isBlank()) {
            throw new IllegalArgumentException("Tên khoản phải thanh toán không được để trống");
        }
        String normalizedName = billName.strip();
        if (normalizedName.codePointCount(0, normalizedName.length()) > 255) {
            throw new IllegalArgumentException("Tên khoản phải thanh toán không được vượt quá 255 ký tự");
        }
        requireDate(dueDate, "Ngày đến hạn");
        if (paymentStatus == null) {
            throw new IllegalArgumentException("Trạng thái thanh toán không được để trống");
        }
        if (fullyPaidAt != null) {
            requireDate(fullyPaidAt, "Ngày trả đủ");
            if (paymentStatus != PaymentStatus.FULLY_PAID) {
                throw new IllegalArgumentException("Chỉ khoản đã trả đủ mới được có ngày trả đủ");
            }
        }
        if (source == null) {
            throw new IllegalArgumentException("Nguồn dữ liệu không được để trống");
        }
        if (source == BillSource.MANUAL && importJobId != null) {
            throw new IllegalArgumentException("Khoản nhập thủ công không được gắn lần nhập CSV");
        }
        if (createdAt == null || updatedAt == null || updatedAt.isBefore(createdAt)) {
            throw new IllegalArgumentException("Thời điểm tạo và cập nhật không hợp lệ");
        }
        this.id = id;
        this.userId = userId;
        this.importJobId = importJobId;
        this.billName = normalizedName;
        this.amountDue = requireAmount(amountDue);
        this.dueDate = dueDate;
        this.paymentStatus = paymentStatus;
        this.fullyPaidAt = fullyPaidAt;
        this.source = source;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    private static BigDecimal requireAmount(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("Số tiền phải thanh toán phải lớn hơn 0");
        }
        BigDecimal normalized = amount.stripTrailingZeros();
        long integerDigits = (long) normalized.precision() - normalized.scale();
        if (integerDigits > 17 || normalized.scale() > 2) {
            throw new IllegalArgumentException("Số tiền chỉ được có tối đa 17 chữ số phần nguyên và 2 chữ số thập phân có nghĩa");
        }
        return amount.setScale(2);
    }

    private static void requireDate(LocalDate date, String field) {
        if (date == null || date.getYear() < 1000 || date.getYear() > 9999) {
            throw new IllegalArgumentException(field + " phải thuộc khoảng 1000-01-01 đến 9999-12-31");
        }
    }
}
