package com.fianceapp.api.financialassessment.application.service;

import com.fianceapp.api.financialassessment.application.model.AssessmentInputsResponse;
import com.fianceapp.api.financialassessment.application.model.BillSummary;
import com.fianceapp.api.financialassessment.application.model.ReserveResponse;
import com.fianceapp.api.financialassessment.domain.model.FinancialAssessment;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;

final class InputRevision {
    private InputRevision() {
    }

    static String calculate(FinancialAssessment assessment, List<AssessmentInputsResponse.Month> months,
                            ReserveResponse reserve, List<BillSummary> bills) {
        MessageDigest digest;
        try {
            digest = MessageDigest.getInstance("SHA-256");
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(exception);
        }
        append(digest, assessment.getId(), assessment.getPeriodStart(), assessment.getPeriodEnd());
        append(digest, reserve.dataStatus(), reserve.availableReserveAmount(), reserve.balanceAsOfDate());
        for (var month : months) {
            append(digest, month.monthStart(), month.incomeAmount(), month.expenseAmount(),
                    month.essentialExpenseAmount(), month.unclassifiedExpenseCount(), month.confirmed());
        }
        for (var bill : bills) {
            append(digest, bill.sourceBillId(), bill.billName(), bill.amountDue(), bill.dueDate(),
                    bill.paymentStatus(), bill.fullyPaidAt());
        }
        return HexFormat.of().formatHex(digest.digest());
    }

    private static void append(MessageDigest digest, Object... fields) {
        for (Object field : fields) {
            digest.update(String.valueOf(field).getBytes(StandardCharsets.UTF_8));
            digest.update((byte) 0);
        }
    }
}
