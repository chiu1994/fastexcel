package cn.idev.excel.receipt.cache;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Lob;
import javax.persistence.PrePersist;
import javax.persistence.PreUpdate;
import javax.persistence.Table;
import javax.persistence.UniqueConstraint;
import java.time.Instant;
import java.util.Objects;

@Entity
@Table(name = "receipt_request_cache",
        uniqueConstraints = @UniqueConstraint(name = "uk_receipt_request_cache_hash", columnNames = "request_hash"))
public class ReceiptRequestCache {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "request_hash", nullable = false, length = 64)
    private String requestHash;

    @Lob
    @Column(name = "raw_request", nullable = false)
    private String rawRequestPayload;

    @Column(name = "expected_total", nullable = false)
    private Long expectedTotal = 0L;

    @Column(name = "success_count", nullable = false)
    private Long successCount = 0L;

    @Column(name = "failure_count", nullable = false)
    private Long failureCount = 0L;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 32)
    private ReceiptRequestStatus status = ReceiptRequestStatus.PENDING;

    @Column(name = "artifact_reference")
    private String artifactReference;

    @Column(name = "artifact_checksum")
    private String artifactChecksum;

    @Column(name = "completed_at")
    private Instant completedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public ReceiptRequestCache() {
    }

    public ReceiptRequestCache(String requestHash) {
        this.requestHash = Objects.requireNonNull(requestHash, "requestHash");
    }

    @PrePersist
    protected void onCreate() {
        Instant now = Instant.now();
        createdAt = now;
        updatedAt = now;
        if (successCount == null) {
            successCount = 0L;
        }
        if (failureCount == null) {
            failureCount = 0L;
        }
        if (expectedTotal == null) {
            expectedTotal = 0L;
        }
        if (status == null) {
            status = ReceiptRequestStatus.PENDING;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public String getRequestHash() {
        return requestHash;
    }

    public void setRequestHash(String requestHash) {
        this.requestHash = Objects.requireNonNull(requestHash, "requestHash");
    }

    public String getRawRequestPayload() {
        return rawRequestPayload;
    }

    public void setRawRequestPayload(String rawRequestPayload) {
        if (rawRequestPayload == null) {
            throw new IllegalArgumentException("rawRequestPayload must not be null");
        }
        this.rawRequestPayload = rawRequestPayload;
    }

    public Long getExpectedTotal() {
        return expectedTotal;
    }

    public void setExpectedTotal(long expectedTotal) {
        if (expectedTotal < 0) {
            throw new IllegalArgumentException("expectedTotal must be zero or greater");
        }
        this.expectedTotal = expectedTotal;
    }

    public Long getSuccessCount() {
        return successCount;
    }

    public void setSuccessCount(long successCount) {
        if (successCount < 0) {
            throw new IllegalArgumentException("successCount must be zero or greater");
        }
        this.successCount = successCount;
    }

    public Long getFailureCount() {
        return failureCount;
    }

    public void setFailureCount(long failureCount) {
        if (failureCount < 0) {
            throw new IllegalArgumentException("failureCount must be zero or greater");
        }
        this.failureCount = failureCount;
    }

    public ReceiptRequestStatus getStatus() {
        return status;
    }

    public void setStatus(ReceiptRequestStatus status) {
        this.status = Objects.requireNonNull(status, "status");
    }

    public String getArtifactReference() {
        return artifactReference;
    }

    public void setArtifactReference(String artifactReference) {
        this.artifactReference = artifactReference;
    }

    public String getArtifactChecksum() {
        return artifactChecksum;
    }

    public void setArtifactChecksum(String artifactChecksum) {
        this.artifactChecksum = artifactChecksum;
    }

    public Instant getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(Instant completedAt) {
        this.completedAt = completedAt;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void incrementSuccess(long delta) {
        validateDelta(delta);
        successCount = safeCount(successCount) + delta;
    }

    public void incrementFailure(long delta) {
        validateDelta(delta);
        failureCount = safeCount(failureCount) + delta;
    }

    private void validateDelta(long delta) {
        if (delta <= 0) {
            throw new IllegalArgumentException("delta must be greater than zero");
        }
    }

    private long safeCount(Long value) {
        return value == null ? 0L : value;
    }

    public long processedCount() {
        return safeCount(successCount) + safeCount(failureCount);
    }

    public boolean needsRegeneration(long currentDataVolume) {
        if (currentDataVolume < 0) {
            throw new IllegalArgumentException("currentDataVolume must be zero or greater");
        }
        if (status != ReceiptRequestStatus.COMPLETED) {
            return true;
        }
        long processed = processedCount();
        if (expectedTotal != null && expectedTotal >= 0 && !expectedTotal.equals(currentDataVolume)) {
            return true;
        }
        return processed != currentDataVolume;
    }
}
