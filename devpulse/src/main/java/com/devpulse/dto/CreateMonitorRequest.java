package com.devpulse.dto;

import com.devpulse.enums.HttpMethodType;
import com.devpulse.validation.ValidWebhookUrl;
import jakarta.validation.constraints.*;

public record CreateMonitorRequest(
        @NotNull(message = "Organization ID is required")
        Long organizationId,

        @NotBlank(message = "Monitor name is required")
        @Size(max = 120, message = "Name cannot exceed 120 characters")
        String name,

        @NotBlank(message = "Target URL is required")
        @Pattern(regexp = "^https?://.+", message = "Target URL must start with http:// or https://")
        String targetUrl,

        HttpMethodType httpMethod,

        @Min(value = 100, message = "Expected status code must be >= 100")
        @Max(value = 599, message = "Expected status code must be <= 599")
        Integer expectedStatusCode,

        @Min(value = 500, message = "Timeout must be at least 500ms")
        @Max(value = 30000, message = "Timeout cannot exceed 30000ms")
        Integer timeoutMs,

        @Min(value = 30, message = "Interval must be at least 30 seconds")
        Integer intervalSeconds,

        @ValidWebhookUrl
        String webhookUrl
) {}
