package com.fianceapp.api.financialassessment.application.service;

import com.fianceapp.api.financialassessment.application.model.AssessmentInputsResponse.Month;
import com.fianceapp.api.financialassessment.application.model.AssessmentValidationResponse;
import com.fianceapp.api.financialassessment.application.model.BillSummary;
import com.fianceapp.api.financialassessment.application.model.InputValidationError;
import com.fianceapp.api.financialassessment.application.model.ReserveResponse;
import com.fianceapp.api.financialassessment.domain.model.ReserveDataStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

final class AssessmentInputValidator {
    private static final int MINIMUM_MONTHS = 3;

    private AssessmentInputValidator() {
    }

    static AssessmentValidationResponse validate(List<Month> months, ReserveResponse reserve, List<BillSummary> bills,
                                                 LocalDate asOfDate) {
        var errors = new ArrayList<InputValidationError>();
        validateMonths(months, errors);
        validateReserve(reserve, errors);
        validateBills(bills, asOfDate, errors);
        return new AssessmentValidationResponse(errors.isEmpty(), errors);
    }

    private static void validateMonths(List<Month> months, List<InputValidationError> errors) {
        if (months.size() < MINIMUM_MONTHS) {
            errors.add(new InputValidationError("monthlyInputs", "monthlyInputs", null, null,
                    "Kỳ đánh giá cần ít nhất %d tháng dữ liệu. Kỳ này có %d tháng."
                            .formatted(MINIMUM_MONTHS, months.size())));
        }

        BigDecimal totalIncome = BigDecimal.ZERO;
        BigDecimal totalEssentialExpense = BigDecimal.ZERO;
        boolean expensesClassified = true;
        for (int index = 0; index < months.size(); index++) {
            Month month = months.get(index);
            String path = "monthlyInputs[" + index + "]";
            String label = YearMonth.from(month.monthStart()).toString();
            totalIncome = totalIncome.add(month.incomeAmount());

            if (!month.confirmed()) {
                errors.add(new InputValidationError(path + ".confirmed", "confirmed", month.monthStart(), null,
                        "Hãy xác nhận số liệu hiện tại của tháng " + label + "."));
            }
            if (month.essentialExpenseAmount() == null || month.unclassifiedExpenseCount() > 0) {
                expensesClassified = false;
                errors.add(new InputValidationError(path + ".essentialExpenseAmount", "essentialExpenseAmount",
                        month.monthStart(), null, "Tháng " + label + " còn khoản chi chưa phân loại thiết yếu."));
            } else {
                totalEssentialExpense = totalEssentialExpense.add(month.essentialExpenseAmount());
            }
        }

        if (totalIncome.signum() <= 0) {
            errors.add(new InputValidationError("monthlyInputs", "incomeAmount", null, null,
                    "Tổng thu nhập trong kỳ phải lớn hơn 0 để đánh giá tỷ lệ tiết kiệm và độ ổn định thu nhập."));
        }
        if (expensesClassified && totalEssentialExpense.signum() <= 0) {
            errors.add(new InputValidationError("monthlyInputs", "essentialExpenseAmount", null, null,
                    "Tổng chi thiết yếu trong kỳ phải lớn hơn 0 để đánh giá khả năng dự phòng tài chính."));
        }
    }

    private static void validateReserve(ReserveResponse reserve, List<InputValidationError> errors) {
        if (reserve.availableReserveAmount() == null) {
            errors.add(new InputValidationError("reserve.availableReserveAmount", "availableReserveAmount", null, null,
                    "Bạn chưa nhập số dư quỹ dự phòng."));
        }
        if (reserve.balanceAsOfDate() == null) {
            errors.add(new InputValidationError("reserve.balanceAsOfDate", "balanceAsOfDate", null, null,
                    "Bạn chưa nhập ngày xác định số dư quỹ dự phòng."));
        }
        if (reserve.availableReserveAmount() != null && reserve.balanceAsOfDate() != null
                && reserve.dataStatus() != ReserveDataStatus.CONFIRMED) {
            errors.add(new InputValidationError("reserve.dataStatus", "dataStatus", null, null,
                    "Bạn chưa xác nhận số dư quỹ dự phòng."));
        }
    }

    private static void validateBills(List<BillSummary> bills, LocalDate asOfDate, List<InputValidationError> errors) {
        boolean hasDueBill = false;
        for (int index = 0; index < bills.size(); index++) {
            BillSummary bill = bills.get(index);
            if (bill.dueDate().isAfter(asOfDate)) {
                continue;
            }

            hasDueBill = true;
            String path = "bills[" + index + "]";
            String billLabel = "Hóa đơn " + bill.billName();
            if ("FULLY_PAID".equals(bill.paymentStatus())) {
                if (bill.fullyPaidAt() == null || bill.fullyPaidAt().isAfter(asOfDate)) {
                    errors.add(new InputValidationError(path + ".fullyPaidAt", "fullyPaidAt", null, bill.sourceBillId(),
                            billLabel + " cần có ngày trả đủ không muộn hơn ngày kiểm tra."));
                }
            } else if (!"NOT_FULLY_PAID".equals(bill.paymentStatus())) {
                errors.add(new InputValidationError(path + ".paymentStatus", "paymentStatus", null, bill.sourceBillId(),
                        billLabel + " chưa xác định đã trả đủ hay chưa."));
            }
        }
        if (!hasDueBill) {
            errors.add(new InputValidationError("bills", "bills", null, null,
                    "Cần ít nhất một hóa đơn đã đến hạn trong kỳ để đánh giá thanh toán đúng hạn."));
        }
    }
}
