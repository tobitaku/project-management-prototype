package com.iufallstudie.pm.common.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI pmOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Projekt- und Aufgabenmanagement API")
                        .description("Prototyp zur IU-Fallstudie DLBITOWAWBI01")
                        .version("0.1.0")
                        .license(new License().name("Prototyp - keine Produktionsnutzung")));
    }
}
