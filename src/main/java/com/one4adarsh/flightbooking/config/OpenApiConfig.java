package com.one4adarsh.flightbooking.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Describes the generated OpenAPI document. springdoc discovers the controllers and DTOs
 * automatically; this bean only supplies the top-level API metadata.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI flightBookingOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Flight Booking API")
                        .description("Register flights and book single seats without overbooking.")
                        .version("v1"));
    }
}
