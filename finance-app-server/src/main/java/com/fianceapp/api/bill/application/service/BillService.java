package com.fianceapp.api.bill.application.service;

import com.fianceapp.api.common.application.transaction.TransactionRunner;
import com.fianceapp.api.bill.application.exception.BillNotFoundException;
import com.fianceapp.api.bill.application.model.BillPageResponse;
import com.fianceapp.api.bill.application.model.BillResponse;
import com.fianceapp.api.bill.application.model.CreateBillRequest;
import com.fianceapp.api.bill.application.model.GetBillsRequest;
import com.fianceapp.api.bill.application.model.UpdateBillRequest;
import com.fianceapp.api.bill.application.repository.BillRepository;
import com.fianceapp.api.bill.application.usecase.BillUseCase;
import com.fianceapp.api.bill.domain.model.Bill;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

public class BillService implements BillUseCase {
    private final BillRepository bills;
    private final TransactionRunner transactions;
    private final Clock clock;

    public BillService(BillRepository bills, TransactionRunner transactions, Clock clock) {
        this.bills = Objects.requireNonNull(bills);
        this.transactions = Objects.requireNonNull(transactions);
        this.clock = Objects.requireNonNull(clock);
    }

    @Override
    public BillResponse create(CreateBillRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Dữ liệu khoản phải thanh toán không được null");
        }
        LocalDateTime now = LocalDateTime.now(clock).truncatedTo(ChronoUnit.MICROS);
        requirePaidAt(request.getFullyPaidAt(), now.toLocalDate());
        Bill bill = new Bill(
                request.getUserId(),
                request.getBillName(),
                request.getAmountDue(),
                request.getDueDate(),
                request.getPaymentStatus(),
                request.getFullyPaidAt(),
                now);
        return transactions.required(() -> BillResponse.from(bills.save(bill)));
    }

    @Override
    public BillPageResponse getBills(GetBillsRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Yêu cầu danh sách khoản phải thanh toán không được null");
        }
        requireUserId(request.getUserId());
        requireDate(request.getFromDate(), "fromDate");
        requireDate(request.getToDate(), "toDate");
        if (request.getFromDate() != null && request.getToDate() != null
                && request.getFromDate().isAfter(request.getToDate())) {
            throw new IllegalArgumentException("fromDate không được sau toDate");
        }
        if (request.getPage() < 0 || request.getSize() < 1 || request.getSize() > 100
                || (long) request.getPage() * request.getSize() > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("page phải >=0, size từ 1 đến 100 và vị trí trang không vượt giới hạn hỗ trợ");
        }
        var result = bills.findByUserId(request.getUserId(), request.getFromDate(), request.getToDate(),
                request.getPaymentStatus(), request.getPage(), request.getSize());
        return new BillPageResponse(result, request.getPage(), request.getSize());
    }

    @Override
    public BillResponse getById(Long userId, Long billId) {
        requireUserId(userId);
        requireBillId(billId);
        return bills.findByIdAndUserId(billId, userId)
                .map(BillResponse::from)
                .orElseThrow(() -> new BillNotFoundException(billId));
    }

    @Override
    public BillResponse update(UpdateBillRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Dữ liệu sửa khoản phải thanh toán không được null");
        }
        requireUserId(request.getUserId());
        requireBillId(request.getBillId());
        if (!request.hasChanges()) {
            throw new IllegalArgumentException("Cần cung cấp ít nhất một trường để cập nhật");
        }
        return transactions.required(() -> {
            Bill current = bills.findByIdAndUserIdForUpdate(request.getBillId(), request.getUserId())
                    .orElseThrow(() -> new BillNotFoundException(request.getBillId()));
            LocalDateTime now = LocalDateTime.now(clock).truncatedTo(ChronoUnit.MICROS);
            Bill updated = new Bill(
                    current.getId(),
                    current.getUserId(),
                    current.getImportJobId(),
                    request.isBillNameProvided() ? request.getBillName() : current.getBillName(),
                    request.isAmountDueProvided() ? request.getAmountDue() : current.getAmountDue(),
                    request.isDueDateProvided() ? request.getDueDate() : current.getDueDate(),
                    request.isPaymentStatusProvided() ? request.getPaymentStatus() : current.getPaymentStatus(),
                    request.isFullyPaidAtProvided() ? request.getFullyPaidAt() : current.getFullyPaidAt(),
                    current.getSource(),
                    current.getCreatedAt(),
                    now);
            requirePaidAt(updated.getFullyPaidAt(), now.toLocalDate());
            return BillResponse.from(bills.save(updated));
        });
    }

    private static void requireUserId(Long userId) {
        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("ID người dùng phải lớn hơn 0");
        }
    }

    private static void requireBillId(Long billId) {
        if (billId == null || billId <= 0) {
            throw new IllegalArgumentException("ID khoản phải thanh toán phải lớn hơn 0");
        }
    }

    private static void requireDate(LocalDate date, String field) {
        if (date != null && (date.getYear() < 1000 || date.getYear() > 9999)) {
            throw new IllegalArgumentException(field + " phải thuộc khoảng 1000-01-01 đến 9999-12-31");
        }
    }

    private static void requirePaidAt(LocalDate date, LocalDate today) {
        if (date != null && date.isAfter(today)) {
            throw new IllegalArgumentException("Ngày trả đủ không được ở tương lai");
        }
    }
}
