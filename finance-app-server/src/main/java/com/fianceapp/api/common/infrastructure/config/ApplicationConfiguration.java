package com.fianceapp.api.common.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
public class ApplicationConfiguration {
    @Bean
    public Clock applicationClock() {
        return Clock.systemDefaultZone();
    }
}
