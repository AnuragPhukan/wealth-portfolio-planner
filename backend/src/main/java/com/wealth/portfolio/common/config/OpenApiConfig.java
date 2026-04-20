package com.wealth.portfolio.common.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI wealthOpenApi() {
        String schemeName = "bearerAuth";
        return new OpenAPI()
            .info(new Info()
                .title("Personal Wealth Portfolio & Goal Planner API")
                .version("v1")
                .description("REST API for portfolio management, goal planning, analytics, recommendations, and auditability."))
            .components(new Components().addSecuritySchemes(schemeName, new SecurityScheme()
                .name(schemeName)
                .type(SecurityScheme.Type.HTTP)
                .scheme("bearer")
                .bearerFormat("JWT")))
            .addSecurityItem(new SecurityRequirement().addList(schemeName));
    }
}
