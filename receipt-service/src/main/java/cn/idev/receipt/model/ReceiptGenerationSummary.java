package cn.idev.receipt.model;

public class ReceiptGenerationSummary {

    private final String requestHash;
    private final ReceiptGenerationStatus status;
    private final boolean servedFromCache;
    private final ReceiptCacheEntry snapshot;

    private ReceiptGenerationSummary(String requestHash,
                                     ReceiptGenerationStatus status,
                                     boolean servedFromCache,
                                     ReceiptCacheEntry snapshot) {
        this.requestHash = requestHash;
        this.status = status;
        this.servedFromCache = servedFromCache;
        this.snapshot = snapshot;
    }

    public static ReceiptGenerationSummary fromCache(String requestHash, ReceiptCacheEntry entry) {
        return new ReceiptGenerationSummary(requestHash,
                entry.getStatus(),
                true,
                entry.copy());
    }

    public static ReceiptGenerationSummary accepted(String requestHash, ReceiptCacheEntry entry) {
        ReceiptCacheEntry safeEntry = entry == null ? null : entry.copy();
        ReceiptGenerationStatus status = safeEntry == null ? ReceiptGenerationStatus.PENDING : safeEntry.getStatus();
        return new ReceiptGenerationSummary(requestHash, status, false, safeEntry);
    }

    public String getRequestHash() {
        return requestHash;
    }

    public ReceiptGenerationStatus getStatus() {
        return status;
    }

    public boolean isServedFromCache() {
        return servedFromCache;
    }

    public ReceiptCacheEntry getSnapshot() {
        return snapshot;
    }
}
