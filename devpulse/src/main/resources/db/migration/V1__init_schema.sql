CREATE TABLE organizations (
                               id BIGSERIAL PRIMARY KEY,
                               name VARCHAR(100) NOT NULL,
                               slug VARCHAR(100) NOT NULL UNIQUE,
                               created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                               updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE users (
                       id BIGSERIAL PRIMARY KEY,
                       organization_id BIGINT,
                       full_name VARCHAR(100) NOT NULL,
                       email VARCHAR(150) NOT NULL UNIQUE,
                       password VARCHAR(255),
                       role VARCHAR(30) NOT NULL,
                       provider VARCHAR(30) NOT NULL DEFAULT 'LOCAL',
                       created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                       CONSTRAINT fk_users_org FOREIGN KEY (organization_id) REFERENCES organizations(id)
);

CREATE TABLE monitors (
                          id BIGSERIAL PRIMARY KEY,
                          organization_id BIGINT NOT NULL,
                          name VARCHAR(120) NOT NULL,
                          target_url VARCHAR(500) NOT NULL,
                          http_method VARCHAR(10) NOT NULL DEFAULT 'GET',
                          expected_status_code INT NOT NULL DEFAULT 200,
                          timeout_ms INT NOT NULL DEFAULT 5000,
                          interval_seconds INT NOT NULL DEFAULT 60,
                          status VARCHAR(20) NOT NULL DEFAULT 'UNKNOWN',
                          webhook_url VARCHAR(500),
                          is_active BOOLEAN NOT NULL DEFAULT TRUE,
                          created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                          updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                          CONSTRAINT fk_monitors_org FOREIGN KEY (organization_id) REFERENCES organizations(id)
);

CREATE TABLE health_check_logs (
                                   id BIGSERIAL PRIMARY KEY,
                                   monitor_id BIGINT NOT NULL,
                                   status_code INT,
                                   response_time_ms INT NOT NULL,
                                   is_up BOOLEAN NOT NULL,
                                   error_message VARCHAR(500),
                                   checked_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                   CONSTRAINT fk_logs_monitor FOREIGN KEY (monitor_id) REFERENCES monitors(id) ON DELETE CASCADE
);

CREATE INDEX idx_monitor_checked ON health_check_logs (monitor_id, checked_at DESC);

CREATE TABLE incidents (
                           id BIGSERIAL PRIMARY KEY,
                           monitor_id BIGINT NOT NULL,
                           title VARCHAR(200) NOT NULL,
                           status VARCHAR(20) NOT NULL,
                           error_summary VARCHAR(500),
                           started_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                           resolved_at TIMESTAMP NULL,
                           acknowledged_by BIGINT NULL,
                           CONSTRAINT fk_incidents_monitor FOREIGN KEY (monitor_id) REFERENCES monitors(id) ON DELETE CASCADE,
                           CONSTRAINT fk_incidents_ack_user FOREIGN KEY (acknowledged_by) REFERENCES users(id)
);