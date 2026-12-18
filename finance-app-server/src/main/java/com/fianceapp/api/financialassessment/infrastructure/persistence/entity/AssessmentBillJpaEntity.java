package com.fianceapp.api.financialassessment.infrastructure.persistence.entity;

import com.fianceapp.api.financialassessment.domain.model.AssessmentBill;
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
@Table(name = "assessment_bills", uniqueConstraints =
        @UniqueConstraint(name = "uk_assessment_source_bill", columnNames = {"assessment_id", "source_bill_id"}))
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AssessmentBillJpaEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "assessment_id", nullable = false)
    private Long assessmentId;

    @Column(name = "source_bill_id")
    private Long sourceBillId;

    @Column(name = "bill_name", nullable = false, length = 255)
    private String billName;

    @Column(name = "amount_due", nullable = false, precision = 19, scale = 2)
    private BigDecimal amountDue;

    @Column(name = "due_date", nullable = false)
    private LocalDate dueDate;

    @Column(name = "payment_status", nullable = false, length = 30)
    private String paymentStatus;

    @Column(name = "fully_paid_at")
    private LocalDate fullyPaidAt;

    public AssessmentBillJpaEntity(Long assessmentId, AssessmentBill bill) {
        this.assessmentId = assessmentId;
        this.sourceBillId = bill.sourceBillId();
        this.billName = bill.billName();
        this.amountDue = bill.amountDue();
        this.dueDate = bill.dueDate();
        this.paymentStatus = bill.paymentStatus();
        this.fullyPaidAt = bill.fullyPaidAt();
    }
}
