CREATE TABLE IF NOT EXISTS clinical_fact (
    fact_id VARCHAR(64) PRIMARY KEY,
    patient_id VARCHAR(64) NOT NULL,
    fact_type VARCHAR(32) NOT NULL,
    statement VARCHAR(16) NOT NULL,
    author VARCHAR(16) NOT NULL,
    basis VARCHAR(128),
    code VARCHAR(64),
    display_name VARCHAR(256),
    replaces_fact_id VARCHAR(64),
    command_id VARCHAR(64) NOT NULL,
    seq_no BIGINT NOT NULL
);

CREATE TABLE IF NOT EXISTS chart_command (
    command_id VARCHAR(64) PRIMARY KEY,
    patient_id VARCHAR(64) NOT NULL,
    snapshot_version BIGINT NOT NULL
);

CREATE TABLE IF NOT EXISTS patient_chart (
    patient_id VARCHAR(64) PRIMARY KEY,
    snapshot_version BIGINT NOT NULL
);
