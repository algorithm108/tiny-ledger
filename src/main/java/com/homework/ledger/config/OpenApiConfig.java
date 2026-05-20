package com.homework.ledger.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI ledgerOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Ledger API")
                        .description("A simple in-memory REST API for recording money movements (deposits and withdrawals), viewing current balance, and viewing transaction history.")
                        .version("1.0.0"));
    }
}

