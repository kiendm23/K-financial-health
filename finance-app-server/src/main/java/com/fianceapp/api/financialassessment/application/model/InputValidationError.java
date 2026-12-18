package com.fianceapp.api.financialassessment.application.model;

import java.time.LocalDate;

public record InputValidationError(String path, String field, LocalDate monthStart, Long billId, String message) {
}
