package com.homelistings.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Exposes Swagger UI at http://localhost:8080/swagger-ui.html
 */
@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
            .info(new Info()
                .title("Home Listings Search API")
                .description("Full-stack home search platform — Spring Boot + Hibernate + PostgreSQL")
                .version("1.0.0")
                .contact(new Contact()
                    .name("Redfin Engineering")
                    .url("https://www.redfin.com"))
                .license(new License().name("MIT")));
    }
}
