package com.devpulse.controller;

import com.devpulse.dto.ApiResponse;
import com.devpulse.dto.CreateMonitorRequest;
import com.devpulse.dto.MonitorResponse;
import com.devpulse.repository.MonitorSummaryProjection;
import com.devpulse.service.HealthCheckService;
import com.devpulse.service.MonitorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/monitors")
@RequiredArgsConstructor
public class MonitorController {

    private final MonitorService monitorService;
    private final HealthCheckService healthCheckService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'ENGINEER')")
    public ResponseEntity<ApiResponse<MonitorResponse>> create(
            @Valid @RequestBody CreateMonitorRequest request) {
        MonitorResponse response = monitorService.createMonitor(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Monitor created successfully", response));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'ENGINEER', 'VIEWER')")
    public ResponseEntity<ApiResponse<MonitorResponse>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("Monitor fetched", monitorService.getMonitorById(id)));
    }

    @GetMapping("/organization/{orgId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'ENGINEER', 'VIEWER')")
    public ResponseEntity<ApiResponse<Page<MonitorResponse>>> getByOrganization(
            @PathVariable Long orgId,
            @PageableDefault(size = 10, sort = "createdAt") Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.ok("Monitors fetched",
                monitorService.getMonitorsByOrganization(orgId, pageable)));
    }

    @GetMapping("/organization/{orgId}/summaries")
    @PreAuthorize("hasAnyRole('ADMIN', 'ENGINEER', 'VIEWER')")
    public ResponseEntity<ApiResponse<List<MonitorSummaryProjection>>> getSummaries(@PathVariable Long orgId) {
        return ResponseEntity.ok(ApiResponse.ok("Monitor summaries fetched",
                monitorService.getMonitorSummaries(orgId)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'ENGINEER')")
    public ResponseEntity<ApiResponse<MonitorResponse>> update(
            @PathVariable Long id,
            @Valid @RequestBody CreateMonitorRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Monitor updated", monitorService.updateMonitor(id, request)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        monitorService.deleteMonitor(id);
        return ResponseEntity.ok(ApiResponse.ok("Monitor deleted", null));
    }

    @PostMapping("/{id}/check")
    @PreAuthorize("hasAnyRole('ADMIN', 'ENGINEER')")
    public ResponseEntity<ApiResponse> triggerCheck(@PathVariable Long id) {
        var result = healthCheckService.checkMonitor(id);
        Map<String, Object> payload = Map.of(
                "monitorId", id,
                "statusCode", result.getStatusCode() != null ? result.getStatusCode() : 0,
                "responseTimeMs", result.getResponseTimeMs(),
                "isUp", result.isUp(),
                "errorMessage", result.getErrorMessage() != null ? result.getErrorMessage() : ""
        );
        return ResponseEntity.ok(ApiResponse.ok("Health check executed", payload));
    }
}