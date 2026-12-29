package com.devpulse.repository;

import com.devpulse.entity.HealthCheckLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.Instant;
import java.util.List;

public interface HealthCheckLogRepository extends JpaRepository<HealthCheckLog, Long> {

    Page<HealthCheckLog> findByMonitorIdOrderByCheckedAtDesc(Long monitorId, Pageable pageable);

    // Used with Java Streams to calculate uptime % over a time window (e.g., last 24h)
    List<HealthCheckLog> findByMonitorIdAndCheckedAtAfter(Long monitorId, Instant since);
}
