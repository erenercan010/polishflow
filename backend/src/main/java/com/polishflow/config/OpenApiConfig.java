package com.polishflow.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Title and description shown at the top of the Swagger UI page. */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI polishFlowOpenApi() {
        return new OpenAPI().info(new Info()
                .title("PolishFlow API")
                .description("REST API of PolishFlow - Smart Polish Vocabulary Trainer")
                .version("0.1.0"));
    }
}
