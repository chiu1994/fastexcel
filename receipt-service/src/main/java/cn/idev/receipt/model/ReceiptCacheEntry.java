package cn.idev.receipt.model;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class ReceiptCacheEntry {

    private String requestHash;
    private ReceiptGenerationStatus status = ReceiptGenerationStatus.PENDING;
    private boolean multiType;
    private List<ReceiptTypeResult> typeResults = new ArrayList<>();
    private ReceiptArtifact artifact;
    private String message;
    private Instant createdAt;
    private Instant updatedAt;

    public static ReceiptCacheEntry processing(String requestHash, ReceiptGenerationRequest request, Instant timestamp) {
        ReceiptCacheEntry entry = new ReceiptCacheEntry();
        entry.requestHash = requestHash;
        entry.status = ReceiptGenerationStatus.PROCESSING;
        entry.multiType = request.isMultiType();
        entry.createdAt = timestamp;
        entry.updatedAt = timestamp;
        List<ReceiptTypeResult> seed = new ArrayList<>();
        request.getBusinessTypes().forEach(type -> seed.add(ReceiptTypeResult.fromRequest(type)));
        entry.typeResults = seed;
        return entry;
    }

    public static ReceiptCacheEntry completed(String requestHash,
                                              List<ReceiptTypeResult> results,
                                              ReceiptArtifact artifact,
                                              Instant timestamp) {
        ReceiptCacheEntry entry = new ReceiptCacheEntry();
        entry.requestHash = requestHash;
        entry.status = ReceiptGenerationStatus.COMPLETED;
        entry.typeResults = cloneResults(results);
        entry.artifact = artifact;
        entry.updatedAt = timestamp;
        entry.createdAt = timestamp;
        entry.multiType = results != null && results.size() > 1;
        return entry;
    }

    public static ReceiptCacheEntry failed(String requestHash,
                                           List<ReceiptTypeResult> results,
                                           String message,
                                           Instant timestamp) {
        ReceiptCacheEntry entry = new ReceiptCacheEntry();
        entry.requestHash = requestHash;
        entry.status = ReceiptGenerationStatus.FAILED;
        entry.typeResults = cloneResults(results);
        entry.message = message;
        entry.updatedAt = timestamp;
        entry.createdAt = timestamp;
        entry.multiType = results != null && results.size() > 1;
        return entry;
    }

    private static List<ReceiptTypeResult> cloneResults(List<ReceiptTypeResult> results) {
        List<ReceiptTypeResult> copies = new ArrayList<>();
        if (results != null) {
            for (ReceiptTypeResult result : results) {
                copies.add(result.copy());
            }
        }
        return copies;
    }

    public ReceiptCacheEntry copy() {
        ReceiptCacheEntry clone = new ReceiptCacheEntry();
        clone.requestHash = this.requestHash;
        clone.status = this.status;
        clone.multiType = this.multiType;
        clone.typeResults = cloneResults(this.typeResults);
        clone.artifact = this.artifact;
        clone.message = this.message;
        clone.createdAt = this.createdAt;
        clone.updatedAt = this.updatedAt;
        return clone;
    }

    public String getRequestHash() {
        return requestHash;
    }

    public void setRequestHash(String requestHash) {
        this.requestHash = requestHash;
    }

    public ReceiptGenerationStatus getStatus() {
        return status;
    }

    public void setStatus(ReceiptGenerationStatus status) {
        this.status = status;
    }

    public boolean isMultiType() {
        return multiType;
    }

    public void setMultiType(boolean multiType) {
        this.multiType = multiType;
    }

    public List<ReceiptTypeResult> getTypeResults() {
        if (typeResults == null) {
            typeResults = new ArrayList<>();
        }
        return typeResults;
    }

    public void setTypeResults(List<ReceiptTypeResult> typeResults) {
        this.typeResults = typeResults == null ? new ArrayList<>() : typeResults;
    }

    public ReceiptArtifact getArtifact() {
        return artifact;
    }

    public void setArtifact(ReceiptArtifact artifact) {
        this.artifact = artifact;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }

    public long totalSuccessCount() {
        return getTypeResults().stream().mapToLong(ReceiptTypeResult::getSuccessCount).sum();
    }

    public long totalFailureCount() {
        return getTypeResults().stream().mapToLong(ReceiptTypeResult::getFailureCount).sum();
    }

    public long totalExpectedCount() {
        return getTypeResults().stream().mapToLong(ReceiptTypeResult::getExpectedCount).sum();
    }
}
