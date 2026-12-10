package com.fianceapp.api.bill.infrastructure.config;

import com.fianceapp.api.common.application.transaction.TransactionRunner;
import com.fianceapp.api.bill.application.repository.BillRepository;
import com.fianceapp.api.bill.application.service.BillService;
import com.fianceapp.api.bill.application.usecase.BillUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
public class BillConfiguration {
    @Bean
    public BillUseCase billUseCase(BillRepository bills, TransactionRunner transactions, Clock clock) {
        return new BillService(bills, transactions, clock);
    }
}
