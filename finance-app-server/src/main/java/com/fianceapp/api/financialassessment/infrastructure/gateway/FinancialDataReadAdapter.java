package com.fianceapp.api.financialassessment.infrastructure.gateway;

import com.fianceapp.api.financialassessment.application.gateway.FinancialDataGateway;
import com.fianceapp.api.financialassessment.application.model.BillSummary;
import com.fianceapp.api.financialassessment.application.model.MonthlyFinancialSummary;
import com.fianceapp.api.financialassessment.domain.model.FinancialAssessment;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

@Component
public class FinancialDataReadAdapter implements FinancialDataGateway {
    private static final String DUE_BILLS = """
            select id, bill_name, amount_due, due_date, payment_status, fully_paid_at
            from bills
            where user_id = :userId
              and due_date between :periodStart and :periodEnd
              and created_at <= :dataCutoffAt and updated_at <= :dataCutoffAt
            order by due_date, id
            """;

    private static final String MONTHLY_TOTALS = """
            select year(transaction_date) as txn_year, month(transaction_date) as txn_month,
                   sum(case when transaction_type = 'INCOME' then amount else 0 end) as income_amount,
                   sum(case when transaction_type = 'EXPENSE' then amount else 0 end) as expense_amount,
                   sum(case when transaction_type = 'EXPENSE' and is_essential = true
                            then amount else 0 end) as essential_amount,
                   count(case when transaction_type = 'EXPENSE' and is_essential is null
                              then 1 end) as unclassified_count
            from financial_transactions
            where user_id = :userId
              and transaction_date between :periodStart and :periodEnd
              and transaction_type in ('INCOME', 'EXPENSE')
              and created_at <= :dataCutoffAt and updated_at <= :dataCutoffAt
            group by year(transaction_date), month(transaction_date)
            """;

    private final NamedParameterJdbcTemplate jdbc;

    public FinancialDataReadAdapter(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    @Transactional(readOnly = true)
    public List<MonthlyFinancialSummary> getMonthlySummaries(Long userId, LocalDate periodStart,
                                                              LocalDate periodEnd, LocalDateTime dataCutoffAt) {
        var parameters = readParameters(userId, periodStart, periodEnd, dataCutoffAt);

        var byMonth = new HashMap<LocalDate, MonthlyFinancialSummary>();
        jdbc.query(MONTHLY_TOTALS, parameters, rs -> {
            LocalDate month = LocalDate.of(rs.getInt("txn_year"), rs.getInt("txn_month"), 1);
            byMonth.put(month, new MonthlyFinancialSummary(month,
                    rs.getBigDecimal("income_amount"), rs.getBigDecimal("expense_amount"),
                    rs.getBigDecimal("essential_amount"), rs.getLong("unclassified_count")));
        });

        var summaries = new ArrayList<MonthlyFinancialSummary>();
        for (LocalDate month = periodStart.withDayOfMonth(1); !month.isAfter(periodEnd); month = month.plusMonths(1)) {
            MonthlyFinancialSummary summary = byMonth.get(month);
            summaries.add(summary == null ? MonthlyFinancialSummary.empty(month) : summary);
        }
        return List.copyOf(summaries);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BillSummary> getDueBills(Long userId, LocalDate periodStart, LocalDate periodEnd,
                                         LocalDateTime dataCutoffAt) {
        var parameters = readParameters(userId, periodStart, periodEnd, dataCutoffAt);
        return jdbc.query(DUE_BILLS, parameters, (rs, index) -> new BillSummary(
                rs.getLong("id"), rs.getString("bill_name"), rs.getBigDecimal("amount_due"),
                rs.getObject("due_date", LocalDate.class), rs.getString("payment_status"),
                rs.getObject("fully_paid_at", LocalDate.class)));
    }

    private MapSqlParameterSource readParameters(Long userId, LocalDate periodStart, LocalDate periodEnd,
                                                 LocalDateTime dataCutoffAt) {
        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("ID người dùng phải lớn hơn 0");
        }
        FinancialAssessment.validatePeriod(periodStart, periodEnd);
        if (dataCutoffAt == null) {
            throw new IllegalArgumentException("Thời điểm đọc dữ liệu không được để trống");
        }
        return new MapSqlParameterSource()
                .addValue("userId", userId)
                .addValue("periodStart", periodStart)
                .addValue("periodEnd", periodEnd)
                .addValue("dataCutoffAt", dataCutoffAt);
    }
}
