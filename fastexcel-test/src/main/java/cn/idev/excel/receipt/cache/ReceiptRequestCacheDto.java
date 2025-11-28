package cn.idev.excel.receipt.cache;

import java.time.Instant;
import java.util.Objects;

public class ReceiptRequestCacheDto {

    private final String requestHash;
    private final ReceiptRequestStatus status;
    private final long expectedTotal;
    private final long successCount;
    private final long failureCount;
    private final String rawRequestPayload;
    private final String artifactReference;
    private final String artifactChecksum;
    private final Instant completedAt;
    private final Instant createdAt;
    private final Instant updatedAt;
    private final boolean regenerationRequired;

    private ReceiptRequestCacheDto(String requestHash,
                                   ReceiptRequestStatus status,
                                   long expectedTotal,
                                   long successCount,
                                   long failureCount,
                                   String rawRequestPayload,
                                   String artifactReference,
                                   String artifactChecksum,
                                   Instant completedAt,
                                   Instant createdAt,
                                   Instant updatedAt,
                                   boolean regenerationRequired) {
        this.requestHash = requestHash;
        this.status = status;
        this.expectedTotal = expectedTotal;
        this.successCount = successCount;
        this.failureCount = failureCount;
        this.rawRequestPayload = rawRequestPayload;
        this.artifactReference = artifactReference;
        this.artifactChecksum = artifactChecksum;
        this.completedAt = completedAt;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.regenerationRequired = regenerationRequired;
    }

    public static ReceiptRequestCacheDto fromEntity(ReceiptRequestCache cache) {
        Objects.requireNonNull(cache, "cache");
        return new ReceiptRequestCacheDto(
                cache.getRequestHash(),
                cache.getStatus(),
                defaultLong(cache.getExpectedTotal()),
                defaultLong(cache.getSuccessCount()),
                defaultLong(cache.getFailureCount()),
                cache.getRawRequestPayload(),
                cache.getArtifactReference(),
                cache.getArtifactChecksum(),
                cache.getCompletedAt(),
                cache.getCreatedAt(),
                cache.getUpdatedAt(),
                false
        );
    }

    private static long defaultLong(Long value) {
        return value == null ? 0L : value;
    }

    public ReceiptRequestCacheDto withRegenerationRequired(boolean regenerationRequired) {
        return new ReceiptRequestCacheDto(
                requestHash,
                status,
                expectedTotal,
                successCount,
                failureCount,
                rawRequestPayload,
                artifactReference,
                artifactChecksum,
                completedAt,
                createdAt,
                updatedAt,
                regenerationRequired
        );
    }

    public String getRequestHash() {
        return requestHash;
    }

    public ReceiptRequestStatus getStatus() {
        return status;
    }

    public long getExpectedTotal() {
        return expectedTotal;
    }

    public long getSuccessCount() {
        return successCount;
    }

    public long getFailureCount() {
        return failureCount;
    }

    public String getRawRequestPayload() {
        return rawRequestPayload;
    }

    public String getArtifactReference() {
        return artifactReference;
    }

    public String getArtifactChecksum() {
        return artifactChecksum;
    }

    public Instant getCompletedAt() {
        return completedAt;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public boolean isRegenerationRequired() {
        return regenerationRequired;
    }
}
