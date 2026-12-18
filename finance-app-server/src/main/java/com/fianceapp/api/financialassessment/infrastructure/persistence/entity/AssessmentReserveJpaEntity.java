package com.fianceapp.api.financialassessment.infrastructure.persistence.entity;

import com.fianceapp.api.financialassessment.domain.model.ReserveDataStatus;
import com.fianceapp.api.financialassessment.domain.model.ReserveInput;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Entity
@Table(name = "assessment_reserves")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AssessmentReserveJpaEntity {
    @Id
    @Column(name = "assessment_id", nullable = false)
    private Long assessmentId;

    @Column(name = "available_reserve_amount", precision = 19, scale = 2)
    private BigDecimal availableReserveAmount;

    @Column(name = "balance_as_of_date")
    private LocalDate balanceAsOfDate;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "data_status", nullable = false, length = 30)
    private ReserveDataStatus dataStatus;

    public AssessmentReserveJpaEntity(ReserveInput reserve) {
        this.assessmentId = reserve.getAssessmentId();
        this.availableReserveAmount = reserve.getAvailableReserveAmount();
        this.balanceAsOfDate = reserve.getBalanceAsOfDate();
        this.dataStatus = reserve.getDataStatus();
    }
}
