package cn.idev.excel.receipt.core.model;

import java.time.Instant;

public class ReceiptStatusSnapshot {

    private final ReceiptJobStatus status;
    private final int totalCount;
    private final int successCount;
    private final int failureCount;
    private final boolean artifactReady;
    private final Instant lastUpdatedAt;
    private final boolean cacheHit;

    public ReceiptStatusSnapshot(ReceiptJobStatus status,
                                 int totalCount,
                                 int successCount,
                                 int failureCount,
                                 boolean artifactReady,
                                 Instant lastUpdatedAt,
                                 boolean cacheHit) {
        this.status = status;
        this.totalCount = totalCount;
        this.successCount = successCount;
        this.failureCount = failureCount;
        this.artifactReady = artifactReady;
        this.lastUpdatedAt = lastUpdatedAt;
        this.cacheHit = cacheHit;
    }

    public ReceiptJobStatus getStatus() {
        return status;
    }

    public int getTotalCount() {
        return totalCount;
    }

    public int getSuccessCount() {
        return successCount;
    }

    public int getFailureCount() {
        return failureCount;
    }

    public boolean isArtifactReady() {
        return artifactReady;
    }

    public Instant getLastUpdatedAt() {
        return lastUpdatedAt;
    }

    public boolean isCacheHit() {
        return cacheHit;
    }
}
