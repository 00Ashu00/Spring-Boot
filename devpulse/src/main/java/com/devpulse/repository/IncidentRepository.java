package com.devpulse.repository;

import com.devpulse.entity.Incident;
import com.devpulse.enums.IncidentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface IncidentRepository extends JpaRepository<Incident, Long> {
    Optional<Incident> findFirstByMonitorIdAndStatusOrderByStartedAtDesc(Long monitorId, IncidentStatus status);

    Page<Incident> findByMonitorOrganizationIdOrderByStartedAtDesc(Long organizationId, Pageable pageable);

    Page<Incident> findByMonitorIdOrderByStartedAtDesc(Long monitorId, Pageable pageable);
}
