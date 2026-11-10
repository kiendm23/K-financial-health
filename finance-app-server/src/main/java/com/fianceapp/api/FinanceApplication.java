package com.fianceapp.api;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class FinanceApplication {

	public static void main(String[] args) {
		SpringApplication.run(FinanceApplication.class, args);
	}
	@Bean
	CommandLineRunner started() {
		return args -> {
			System.out.println("SERVER FINANCE APP STARTED SUCCESSFULLY!");
			System.out.println("http://localhost:8080");
		};
	}
}
