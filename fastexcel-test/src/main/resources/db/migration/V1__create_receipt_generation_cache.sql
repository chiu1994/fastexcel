CREATE TABLE IF NOT EXISTS receipt_generation_cache (
    request_hash VARCHAR(128) NOT NULL,
    request_payload_json TEXT NOT NULL,
    requested_types VARCHAR(255) NOT NULL,
    expected_total INT NOT NULL DEFAULT 0,
    success_count INT NOT NULL DEFAULT 0,
    failure_count INT NOT NULL DEFAULT 0,
    status VARCHAR(32) NOT NULL DEFAULT 'PENDING',
    artifact_path VARCHAR(512),
    artifact_type VARCHAR(64),
    error_message TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (request_hash)
);

CREATE INDEX IF NOT EXISTS idx_receipt_generation_cache_status
    ON receipt_generation_cache (status);
