package com.devpulse.service;

import com.devpulse.entity.HealthCheckLog;
import com.devpulse.entity.Incident;
import com.devpulse.entity.Monitor;
import com.devpulse.enums.IncidentStatus;
import com.devpulse.enums.MonitorStatus;
import com.devpulse.exception.ResourceNotFoundException;
import com.devpulse.repository.HealthCheckLogRepository;
import com.devpulse.repository.IncidentRepository;
import com.devpulse.repository.MonitorRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.time.Instant;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class HealthCheckService {

    private final RestClient restClient;
    private final MonitorRepository monitorRepository;
    private final HealthCheckLogRepository logRepository;
    private final IncidentRepository incidentRepository;

    @Transactional
    public HealthCheckLog checkMonitor(Long monitorId) {
        Monitor monitor = monitorRepository.findByIdWithOrganization(monitorId)
                .orElseThrow(() -> new ResourceNotFoundException("Monitor not found: " + monitorId));

        long start = System.currentTimeMillis();
        Integer statusCode = null;
        boolean isUp = false;
        String errorMessage = null;

        try {
            statusCode = restClient.get()
                    .uri(monitor.getTargetUrl())
                    .retrieve()
                    .toBodilessEntity()
                    .getStatusCode()
                    .value();

            isUp = (statusCode == monitor.getExpectedStatusCode());
            if (!isUp) {
                errorMessage = "Expected status " + monitor.getExpectedStatusCode() + " but got " + statusCode;
            }
        } catch (RestClientResponseException ex) {
            statusCode = ex.getStatusCode().value();
            errorMessage = "HTTP error " + statusCode + ": " + ex.getStatusText();
        } catch (Exception ex) {
            errorMessage = ex.getMessage() != null ? ex.getMessage() : "Connection failed";
        }

        int responseTimeMs = (int) (System.currentTimeMillis() - start);

        HealthCheckLog checkLog = HealthCheckLog.builder()
                .monitor(monitor)
                .statusCode(statusCode)
                .responseTimeMs(responseTimeMs)
                .isUp(isUp)
                .errorMessage(errorMessage != null && errorMessage.length() > 500
                        ? errorMessage.substring(0, 500) : errorMessage)
                .build();
        logRepository.save(checkLog);

        handleStatusTransition(monitor, isUp, errorMessage);
        return checkLog;
    }

    private void handleStatusTransition(Monitor monitor, boolean isUp, String errorMessage) {
        if (isUp) {
            monitor.setStatus(MonitorStatus.UP);
            incidentRepository.findFirstByMonitorIdAndStatusOrderByStartedAtDesc(
                    monitor.getId(), IncidentStatus.OPEN
            ).ifPresent(incident -> {
                incident.setStatus(IncidentStatus.RESOLVED);
                incident.setResolvedAt(Instant.now());
                incidentRepository.save(incident);
                log.info("Incident {} RESOLVED for monitor '{}'", incident.getId(), monitor.getName());
                sendWebhookAlert(monitor, "RESOLVED: " + monitor.getName() + " is back UP.");
            });
        } else {
            monitor.setStatus(MonitorStatus.DOWN);
            boolean hasOpenIncident = incidentRepository.findFirstByMonitorIdAndStatusOrderByStartedAtDesc(
                    monitor.getId(), IncidentStatus.OPEN
            ).isPresent();

            if (!hasOpenIncident) {
                Incident incident = Incident.builder()
                        .monitor(monitor)
                        .title(monitor.getName() + " is DOWN")
                        .status(IncidentStatus.OPEN)
                        .errorSummary(errorMessage)
                        .build();
                incidentRepository.save(incident);
                log.warn("New Incident {} OPENED for monitor '{}': {}", incident.getId(), monitor.getName(), errorMessage);
                sendWebhookAlert(monitor, "DOWN: " + monitor.getName() + " — " + errorMessage);
            }
        }
        monitorRepository.save(monitor);
    }

    private void sendWebhookAlert(Monitor monitor, String message) {
        if (monitor.getWebhookUrl() == null || monitor.getWebhookUrl().isBlank()) {
            return;
        }
        try {
            // Compatible with both Slack {"text": "..."} and Discord {"content": "..."}
            restClient.post()
                    .uri(monitor.getWebhookUrl())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("content", message, "text", message))
                    .retrieve()
                    .toBodilessEntity();
            log.info("Webhook alert sent for monitor '{}'", monitor.getName());
        } catch (Exception ex) {
            log.error("Failed to send webhook alert for monitor '{}': {}", monitor.getName(), ex.getMessage());
        }
    }
}