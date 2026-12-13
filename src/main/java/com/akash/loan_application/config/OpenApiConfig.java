package com.akash.loan_application.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI loanApplicationOpenAPI() {
        return new OpenAPI().info(new Info()
                .title("Loan Application API")
                .description("Manages loan applications. Reads applicant data from user-service over REST.")
                .version("v1"));
    }
}
