package com.devpulse.dto;

import com.devpulse.enums.IncidentStatus;
import java.time.Instant;

public record IncidentResponse(
        Long id,
        Long monitorId,
        String monitorName,
        String title,
        IncidentStatus status,
        String errorSummary,
        Instant startedAt,
        Instant resolvedAt,
        Long acknowledgedByUserId
) {}
