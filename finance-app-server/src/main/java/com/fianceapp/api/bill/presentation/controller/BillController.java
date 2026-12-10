package com.fianceapp.api.bill.presentation.controller;

import com.fianceapp.api.common.security.AuthenticatedUser;
import com.fianceapp.api.bill.application.model.BillPageResponse;
import com.fianceapp.api.bill.application.model.BillResponse;
import com.fianceapp.api.bill.application.model.CreateBillRequest;
import com.fianceapp.api.bill.application.model.GetBillsRequest;
import com.fianceapp.api.bill.application.model.UpdateBillRequest;
import com.fianceapp.api.bill.application.usecase.BillUseCase;
import com.fianceapp.api.bill.domain.model.PaymentStatus;
import com.fianceapp.api.bill.presentation.dto.CreateBillHttpRequest;
import com.fianceapp.api.bill.presentation.dto.UpdateBillHttpRequest;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.time.LocalDate;
import java.util.Objects;

@RestController
@RequestMapping("/api/bills")
@PreAuthorize("isAuthenticated()")
public class BillController {
    private final BillUseCase bills;

    public BillController(BillUseCase bills) {
        this.bills = Objects.requireNonNull(bills);
    }

    @PostMapping
    public ResponseEntity<BillResponse> create(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @Valid @RequestBody CreateBillHttpRequest request) {
        CreateBillRequest applicationRequest = new CreateBillRequest(
                requireUserId(principal),
                request.getBillName(),
                request.getAmountDue(),
                request.getDueDate(),
                request.getPaymentStatus(),
                request.getFullyPaidAt());
        BillResponse response = bills.create(applicationRequest);
        return ResponseEntity.created(URI.create("/api/bills/" + response.getId())).body(response);
    }

    @GetMapping
    public ResponseEntity<BillPageResponse> getBills(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @RequestParam(name = "fromDate", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(name = "toDate", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
            @RequestParam(name = "paymentStatus", required = false) PaymentStatus paymentStatus,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "20") int size) {
        GetBillsRequest request = new GetBillsRequest(
                requireUserId(principal),
                fromDate,
                toDate,
                paymentStatus,
                page,
                size);
        return ResponseEntity.ok(bills.getBills(request));
    }

    @GetMapping("/{billId}")
    public ResponseEntity<BillResponse> getById(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @PathVariable("billId") Long billId) {
        return ResponseEntity.ok(bills.getById(requireUserId(principal), billId));
    }

    @PatchMapping("/{billId}")
    public ResponseEntity<BillResponse> update(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @PathVariable("billId") Long billId,
            @RequestBody UpdateBillHttpRequest request) {
        UpdateBillRequest applicationRequest = new UpdateBillRequest(
                requireUserId(principal),
                billId,
                request.getBillName(),
                request.isBillNameProvided(),
                request.getAmountDue(),
                request.isAmountDueProvided(),
                request.getDueDate(),
                request.isDueDateProvided(),
                request.getPaymentStatus(),
                request.isPaymentStatusProvided(),
                request.getFullyPaidAt(),
                request.isFullyPaidAtProvided());
        return ResponseEntity.ok(bills.update(applicationRequest));
    }

    private Long requireUserId(AuthenticatedUser principal) {
        if (principal == null) {
            throw new AuthenticationCredentialsNotFoundException("Vui lòng đăng nhập để tiếp tục.");
        }
        return principal.id();
    }
}
