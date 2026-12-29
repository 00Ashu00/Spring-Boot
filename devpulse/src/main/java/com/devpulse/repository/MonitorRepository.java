package com.devpulse.repository;

import com.devpulse.entity.Monitor;
import com.devpulse.enums.MonitorStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface MonitorRepository extends JpaRepository<Monitor, Long> {

    Page<Monitor> findByOrganizationId(Long organizationId, Pageable pageable);

    List<MonitorSummaryProjection> findSummariesByOrganizationId(Long organizationId);

    List<Monitor> findByIsActiveTrue();

    List<Monitor> findByOrganizationIdAndStatus(Long organizationId, MonitorStatus status);

    @Query("SELECT m FROM Monitor m JOIN FETCH m.organization WHERE m.id = :id")
    Optional<Monitor> findByIdWithOrganization(@Param("id") Long id);
}
