package com.marcosmachorro.techtest.petsapi.common.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI petStoreOpenApi(
            @Value("${spring.application.name}") String applicationName,
            @Value("${app.openapi.version}") String apiVersion,
            @Value("${app.openapi.description}") String apiDescription) {

        return new OpenAPI()
                .info(new Info()
                        .title(applicationName + " API")
                        .version(apiVersion)
                        .description(apiDescription))
                .addServersItem(new Server()
                        .url("/")
                        .description("Local API server"));
    }
}
