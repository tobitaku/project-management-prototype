package com.iufallstudie.pm.common.config;

import jakarta.validation.constraints.NotEmpty;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@Validated
@ConfigurationProperties(prefix = "pm.cors")
public record CorsSettings(
        @NotEmpty List<String> allowedOrigins
) {
}
