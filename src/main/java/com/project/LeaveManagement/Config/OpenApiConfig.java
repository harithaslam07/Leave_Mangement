package com.project.LeaveManagement.Config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI leaveManagementOpenAPI() {
        return new OpenAPI().info(new Info()
                .title("Leave Management API")
                .description("Apply, approve, reject and track employee leave")
                .version("1.0"));
    }
}