package com.devpulse.service;

import com.devpulse.dto.CreateMonitorRequest;
import com.devpulse.dto.MonitorResponse;
import com.devpulse.entity.Monitor;
import com.devpulse.entity.Organization;
import com.devpulse.enums.HttpMethodType;
import com.devpulse.exception.ResourceNotFoundException;
import com.devpulse.repository.MonitorRepository;
import com.devpulse.repository.MonitorSummaryProjection;
import com.devpulse.repository.OrganizationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MonitorService {

    private final MonitorRepository monitorRepository;
    private final OrganizationRepository organizationRepository;

    @Transactional
    public MonitorResponse createMonitor(CreateMonitorRequest req) {
        Organization org = organizationRepository.findById(req.organizationId())
                .orElseThrow(() -> new ResourceNotFoundException("Organization not found: " + req.organizationId()));

        Monitor monitor = Monitor.builder()
                .organization(org)
                .name(req.name())
                .targetUrl(req.targetUrl())
                .httpMethod(req.httpMethod() != null ? req.httpMethod() : HttpMethodType.GET)
                .expectedStatusCode(req.expectedStatusCode() != null ? req.expectedStatusCode() : 200)
                .timeoutMs(req.timeoutMs() != null ? req.timeoutMs() : 5000)
                .intervalSeconds(req.intervalSeconds() != null ? req.intervalSeconds() : 60)
                .webhookUrl(req.webhookUrl())
                .build();

        return toResponse(monitorRepository.save(monitor));
    }

    @Transactional(readOnly = true)
    public MonitorResponse getMonitorById(Long id) {
        Monitor monitor = monitorRepository.findByIdWithOrganization(id)
                .orElseThrow(() -> new ResourceNotFoundException("Monitor not found: " + id));
        return toResponse(monitor);
    }

    @Transactional(readOnly = true)
    public Page<MonitorResponse> getMonitorsByOrganization(Long orgId, Pageable pageable) {
        return monitorRepository.findByOrganizationId(orgId, pageable)
                .map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public List<MonitorSummaryProjection> getMonitorSummaries(Long orgId) {
        return monitorRepository.findSummariesByOrganizationId(orgId);
    }

    @Transactional
    public MonitorResponse updateMonitor(Long id, CreateMonitorRequest req) {
        Monitor monitor = monitorRepository.findByIdWithOrganization(id)
                .orElseThrow(() -> new ResourceNotFoundException("Monitor not found: " + id));

        monitor.setName(req.name());
        monitor.setTargetUrl(req.targetUrl());
        if (req.httpMethod() != null) monitor.setHttpMethod(req.httpMethod());
        if (req.expectedStatusCode() != null) monitor.setExpectedStatusCode(req.expectedStatusCode());
        if (req.timeoutMs() != null) monitor.setTimeoutMs(req.timeoutMs());
        if (req.intervalSeconds() != null) monitor.setIntervalSeconds(req.intervalSeconds());
        monitor.setWebhookUrl(req.webhookUrl());

        return toResponse(monitorRepository.save(monitor));
    }

    @Transactional
    public void deleteMonitor(Long id) {
        if (!monitorRepository.existsById(id)) {
            throw new ResourceNotFoundException("Monitor not found: " + id);
        }
        monitorRepository.deleteById(id);
    }

    private MonitorResponse toResponse(Monitor m) {
        return new MonitorResponse(
                m.getId(),
                m.getOrganization().getId(),
                m.getName(),
                m.getTargetUrl(),
                m.getHttpMethod(),
                m.getExpectedStatusCode(),
                m.getTimeoutMs(),
                m.getIntervalSeconds(),
                m.getStatus(),
                m.getWebhookUrl(),
                m.isActive(),
                m.getCreatedAt(),
                m.getUpdatedAt()
        );
    }
}