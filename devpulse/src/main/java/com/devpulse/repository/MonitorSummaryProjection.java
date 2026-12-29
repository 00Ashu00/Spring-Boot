package com.devpulse.repository;

import com.devpulse.enums.MonitorStatus;

public interface MonitorSummaryProjection {
    Long getId();
    String getName();
    String getTargetUrl();
    MonitorStatus getStatus();
    boolean getIsActive();
}
