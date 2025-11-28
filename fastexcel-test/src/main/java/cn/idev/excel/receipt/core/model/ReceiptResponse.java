package cn.idev.excel.receipt.core.model;

import java.time.Instant;

public class ReceiptResponse {

    private final String requestHash;
    private final ReceiptJobStatus status;
    private final int totalCount;
    private final int successCount;
    private final int failureCount;
    private final boolean cacheHit;
    private final String downloadUrl;
    private final Instant lastUpdatedAt;

    public ReceiptResponse(String requestHash,
                           ReceiptJobStatus status,
                           int totalCount,
                           int successCount,
                           int failureCount,
                           boolean cacheHit,
                           String downloadUrl,
                           Instant lastUpdatedAt) {
        this.requestHash = requestHash;
        this.status = status;
        this.totalCount = totalCount;
        this.successCount = successCount;
        this.failureCount = failureCount;
        this.cacheHit = cacheHit;
        this.downloadUrl = downloadUrl;
        this.lastUpdatedAt = lastUpdatedAt;
    }

    public String getRequestHash() {
        return requestHash;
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

    public boolean isCacheHit() {
        return cacheHit;
    }

    public String getDownloadUrl() {
        return downloadUrl;
    }

    public Instant getLastUpdatedAt() {
        return lastUpdatedAt;
    }
}
