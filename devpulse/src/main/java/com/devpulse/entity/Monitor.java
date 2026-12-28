package com.devpulse.entity;

import com.devpulse.enums.HttpMethodType;
import com.devpulse.enums.MonitorStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.envers.Audited;
import org.hibernate.envers.RelationTargetAuditMode;
import java.time.Instant;

@Entity
@Table(name = "monitors")
@Audited
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Monitor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "organization_id", nullable = false)
    @Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
    private Organization organization;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(name = "target_url", nullable = false, length = 500)
    private String targetUrl;

    @Enumerated(EnumType.STRING)
    @Column(name = "http_method", nullable = false, length = 10)
    @Builder.Default
    private HttpMethodType httpMethod = HttpMethodType.GET;

    @Column(name = "expected_status_code", nullable = false)
    @Builder.Default
    private int expectedStatusCode = 200;

    @Column(name = "timeout_ms", nullable = false)
    @Builder.Default
    private int timeoutMs = 5000;

    @Column(name = "interval_seconds", nullable = false)
    @Builder.Default
    private int intervalSeconds = 60;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private MonitorStatus status = MonitorStatus.UNKNOWN;

    @Column(name = "webhook_url", length = 500)
    private String webhookUrl;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private boolean isActive = true;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}