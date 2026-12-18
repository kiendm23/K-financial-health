package com.fianceapp.api.financialassessment.infrastructure.persistence.entity;

import com.fianceapp.api.financialassessment.domain.model.MonthlyInput;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Entity
@Table(name = "assessment_monthly_inputs", uniqueConstraints =
        @UniqueConstraint(name = "uk_assessment_month", columnNames = {"assessment_id", "month_start"}))
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AssessmentMonthlyInputJpaEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "assessment_id", nullable = false)
    private Long assessmentId;

    @Column(name = "month_start", nullable = false)
    private LocalDate monthStart;

    @Column(name = "income_amount", precision = 19, scale = 2)
    private BigDecimal incomeAmount;

    @Column(name = "expense_amount", precision = 19, scale = 2)
    private BigDecimal expenseAmount;

    @Column(name = "essential_expense_amount", precision = 19, scale = 2)
    private BigDecimal essentialExpenseAmount;

    @Column(name = "is_confirmed", nullable = false)
    private boolean confirmed;

    public AssessmentMonthlyInputJpaEntity(Long assessmentId, LocalDate monthStart) {
        this.assessmentId = assessmentId;
        this.monthStart = monthStart;
    }

    public void confirm(MonthlyInput month) {
        incomeAmount = month.incomeAmount();
        expenseAmount = month.expenseAmount();
        essentialExpenseAmount = month.essentialExpenseAmount();
        confirmed = true;
    }

    public void unconfirm() {
        confirmed = false;
    }
}
