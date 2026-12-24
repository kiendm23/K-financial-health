package com.fianceapp.api.assessmentscoring.domain.service;

import com.fianceapp.api.common.formula.ArithmeticExpression;
import com.fianceapp.api.common.formula.FormulaExpressionContract;
import com.fianceapp.api.assessmentscoring.domain.model.IndicatorValue;
import com.fianceapp.api.assessmentscoring.domain.model.PeriodFinancialTotals;
import com.fianceapp.api.assessmentscoring.domain.model.ScoringConfiguration.Indicator;
import com.fianceapp.api.assessmentscoring.domain.model.ScoringInputs;
import com.fianceapp.api.assessmentscoring.domain.model.ScoringInputs.Bill;

import java.math.BigDecimal;
import java.math.MathContext;
import java.time.LocalDate;
import java.util.HashMap;

public final class IndicatorValueCalculator {
    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);
    private static final MathContext CALCULATION_PRECISION = MathContext.DECIMAL128;

    private IndicatorValueCalculator() {
    }

    public static IndicatorValue calculate(Indicator indicator, ScoringInputs inputs, PeriodFinancialTotals totals) {
        if (indicator.arithmeticExpression()) {
            var expression = ArithmeticExpression.parse(indicator.formulaExpression());
            var values = new HashMap<String, BigDecimal>();
            BigDecimal result = expression.evaluate(name -> {
                if (!FormulaExpressionContract.VARIABLES.contains(name)) {
                    throw new IllegalArgumentException("Đầu vào không được hỗ trợ: " + name);
                }
                return values.computeIfAbsent(name, key -> resolveVariable(key, inputs, totals));
            });
            return new IndicatorValue(indicator.modelIndicatorId(), result);
        }
        String implementationKey = indicator.formulaImplementationKey();
        BigDecimal numericValue = switch (implementationKey) {
            case "SAVING_RATE_V1" -> savingRate(totals);
            case "DEFICIT_MONTH_RATE_V1" -> deficitMonthRate(totals);
            case "RESERVE_MONTHS_V1" -> reserveMonths(inputs.availableReserveAmount(), totals);
            case "ON_TIME_PAYMENT_RATE_V1" -> onTimePaymentRate(inputs);
            case "INCOME_VARIATION_COEFFICIENT_V1" -> incomeVariationCoefficient(totals);
            case null, default -> throw new IllegalArgumentException(
                    "Chưa có bộ tính cho khóa công thức " + implementationKey);
        };
        return new IndicatorValue(indicator.modelIndicatorId(), numericValue);
    }

    private static BigDecimal savingRate(PeriodFinancialTotals totals) {
        BigDecimal income = totals.totalIncome();
        if (income == null || income.signum() <= 0) {
            throw new IllegalArgumentException("Tổng thu nhập trong kỳ phải lớn hơn 0 để tính SR");
        }

        BigDecimal savings = income.subtract(totals.totalExpense());
        return percentage(savings, income);
    }

    private static BigDecimal deficitMonthRate(PeriodFinancialTotals totals) {
        int monthCount = requireMonthCount(totals);
        int deficitMonthCount = totals.deficitMonthCount();
        if (deficitMonthCount < 0 || deficitMonthCount > monthCount) {
            throw new IllegalArgumentException("Số tháng chi vượt thu phải nằm trong khoảng từ 0 đến số tháng của kỳ");
        }

        return percentage(BigDecimal.valueOf(deficitMonthCount), BigDecimal.valueOf(monthCount));
    }

    private static BigDecimal reserveMonths(BigDecimal reserveAmount, PeriodFinancialTotals totals) {
        if (reserveAmount == null || reserveAmount.signum() < 0) {
            throw new IllegalArgumentException("Cần số dư quỹ dự phòng từ 0 trở lên để tính RM");
        }
        int monthCount = requireMonthCount(totals);
        BigDecimal essentialExpense = totals.totalEssentialExpense();
        if (essentialExpense == null || essentialExpense.signum() <= 0) {
            throw new IllegalArgumentException("Tổng chi thiết yếu trong kỳ phải lớn hơn 0 để tính RM");
        }

        BigDecimal reserveTimesMonthCount = reserveAmount.multiply(BigDecimal.valueOf(monthCount));
        return reserveTimesMonthCount.divide(essentialExpense, CALCULATION_PRECISION);
    }

    private static int requireMonthCount(PeriodFinancialTotals totals) {
        int monthCount = totals.monthCount();
        if (monthCount == 0) {
            throw new IllegalArgumentException("Cần số liệu tháng đã chốt để tính đặc trưng");
        }
        return monthCount;
    }

    private static BigDecimal onTimePaymentRate(ScoringInputs inputs) {
        BillCounts counts = billCounts(inputs);
        if (counts.due() == 0) {
            throw new IllegalArgumentException("Cần ít nhất một hóa đơn đã đến hạn trong kỳ để tính OTR");
        }
        return percentage(BigDecimal.valueOf(counts.onTime()), BigDecimal.valueOf(counts.due()));
    }

    private record BillCounts(int onTime, int due) {}

    private static BillCounts billCounts(ScoringInputs inputs) {
        LocalDate cutoffDate = inputs.dataCutoffAt().toLocalDate();
        int dueBillCount = 0;
        int onTimeBillCount = 0;
        for (Bill bill : inputs.bills()) {
            LocalDate dueDate = bill.dueDate();
            if (dueDate == null) {
                throw new IllegalArgumentException("Hóa đơn trong bản chốt thiếu ngày đến hạn");
            }
            if (dueDate.isBefore(inputs.periodStart()) || dueDate.isAfter(inputs.periodEnd())
                    || dueDate.isAfter(cutoffDate)) {
                continue;
            }

            dueBillCount++;
            if (isPaidOnTime(bill, cutoffDate)) {
                onTimeBillCount++;
            }
        }
        return new BillCounts(onTimeBillCount, dueBillCount);
    }

    private static boolean isPaidOnTime(Bill bill, LocalDate cutoffDate) {
        String label = bill.sourceBillId() == null
                ? "Hóa đơn đến hạn ngày " + bill.dueDate()
                : "Hóa đơn " + bill.sourceBillId();
        LocalDate paidAt = bill.fullyPaidAt();
        if ("NOT_FULLY_PAID".equals(bill.paymentStatus())) {
            if (paidAt != null) {
                throw new IllegalArgumentException(label + " có ngày trả đủ nhưng trạng thái là chưa trả đủ");
            }
            return false;
        }
        if (!"FULLY_PAID".equals(bill.paymentStatus())) {
            throw new IllegalArgumentException(label + " chưa xác định tình trạng trả đủ tiền");
        }
        if (paidAt == null || paidAt.isAfter(cutoffDate)) {
            throw new IllegalArgumentException(label + " cần có ngày trả đủ không muộn hơn ngày chốt");
        }
        return !paidAt.isAfter(bill.dueDate());
    }

    private static BigDecimal incomeVariationCoefficient(PeriodFinancialTotals totals) {
        BigDecimal totalIncome = totals.totalIncome();
        if (totalIncome == null || totalIncome.signum() <= 0) {
            throw new IllegalArgumentException("Thu nhập bình quân theo tháng phải lớn hơn 0 để tính CVI");
        }

        BigDecimal meanMonthlyIncome = average(totalIncome, totals);
        return percentage(incomeStandardDeviation(totals), meanMonthlyIncome);
    }

    private static BigDecimal incomeStandardDeviation(PeriodFinancialTotals totals) {
        BigDecimal monthCount = BigDecimal.valueOf(requireMonthCount(totals));
        BigDecimal meanMonthlyIncome = average(totals.totalIncome(), totals);
        BigDecimal sumSquaredDeviations = BigDecimal.ZERO;
        for (BigDecimal income : totals.monthlyIncomeAmounts()) {
            BigDecimal deviation = income.subtract(meanMonthlyIncome);
            sumSquaredDeviations = sumSquaredDeviations.add(deviation.multiply(deviation));
        }

        BigDecimal variance = sumSquaredDeviations.divide(monthCount, CALCULATION_PRECISION);
        BigDecimal standardDeviation = variance.sqrt(CALCULATION_PRECISION);
        return standardDeviation;
    }

    private static BigDecimal average(BigDecimal amount, PeriodFinancialTotals totals) {
        return amount.divide(BigDecimal.valueOf(requireMonthCount(totals)), CALCULATION_PRECISION);
    }

    private static BigDecimal resolveVariable(String name, ScoringInputs inputs, PeriodFinancialTotals totals) {
        return switch (name) {
            case "totalIncome" -> totals.totalIncome();
            case "totalExpense" -> totals.totalExpense();
            case "totalEssentialExpense" -> totals.totalEssentialExpense();
            case "monthCount" -> BigDecimal.valueOf(requireMonthCount(totals));
            case "deficitMonthCount" -> BigDecimal.valueOf(totals.deficitMonthCount());
            case "availableReserveAmount" -> {
                if (inputs.availableReserveAmount() == null || inputs.availableReserveAmount().signum() < 0) {
                    throw new IllegalArgumentException("Cần số dư quỹ dự phòng từ 0 trở lên");
                }
                yield inputs.availableReserveAmount();
            }
            case "averageEssentialExpense" -> average(totals.totalEssentialExpense(), totals);
            case "meanMonthlyIncome" -> average(totals.totalIncome(), totals);
            case "incomeStandardDeviation" -> incomeStandardDeviation(totals);
            case "onTimePaidBillCount", "onTimeFullyPaidBillCount" -> BigDecimal.valueOf(billCounts(inputs).onTime());
            case "eligibleBillCount", "dueBillCount" -> BigDecimal.valueOf(billCounts(inputs).due());
            default -> throw new IllegalArgumentException("Đầu vào không được hỗ trợ: " + name);
        };
    }

    private static BigDecimal percentage(BigDecimal numerator, BigDecimal denominator) {
        return numerator.multiply(HUNDRED).divide(denominator, CALCULATION_PRECISION);
    }
}
