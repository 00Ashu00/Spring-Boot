package com.devpulse.dto;

import com.devpulse.enums.HttpMethodType;
import com.devpulse.enums.MonitorStatus;
import java.time.Instant;

public record MonitorResponse(
        Long id,
        Long organizationId,
        String name,
        String targetUrl,
        HttpMethodType httpMethod,
        int expectedStatusCode,
        int timeoutMs,
        int intervalSeconds,
        MonitorStatus status,
        String webhookUrl,
        boolean isActive,
        Instant createdAt,
        Instant updatedAt
) {}