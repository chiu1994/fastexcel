package cn.idev.excel.receipt.core;

import cn.idev.excel.receipt.core.model.ReceiptArtifact;
import cn.idev.excel.receipt.core.model.ReceiptJobStatus;
import cn.idev.excel.receipt.core.model.ReceiptStatusSnapshot;
import cn.idev.excel.receipt.core.model.ReceiptSubmissionCommand;
import java.time.Instant;

class ReceiptCacheEntry {

    private final ReceiptSubmissionCommand command;
    private ReceiptArtifact artifact;
    private ReceiptJobStatus status = ReceiptJobStatus.PENDING;
    private int successCount;
    private int failureCount;
    private Instant lastUpdatedAt = Instant.now();

    ReceiptCacheEntry(ReceiptSubmissionCommand command) {
        this.command = command;
    }

    synchronized void markProcessing() {
        this.status = ReceiptJobStatus.PROCESSING;
        this.lastUpdatedAt = Instant.now();
    }

    synchronized void markSuccess(ReceiptArtifact artifact) {
        this.status = ReceiptJobStatus.COMPLETED;
        this.successCount = command.expectedCount();
        this.failureCount = 0;
        this.artifact = artifact;
        this.lastUpdatedAt = Instant.now();
    }

    synchronized void markFailure() {
        this.status = ReceiptJobStatus.FAILED;
        this.successCount = 0;
        this.failureCount = command.expectedCount();
        this.artifact = null;
        this.lastUpdatedAt = Instant.now();
    }

    synchronized ReceiptStatusSnapshot snapshot(boolean cacheHit) {
        return new ReceiptStatusSnapshot(
            status,
            command.expectedCount(),
            successCount,
            failureCount,
            artifact != null,
            lastUpdatedAt,
            cacheHit
        );
    }

    synchronized ReceiptArtifact getArtifact() {
        return artifact;
    }

    int expectedCount() {
        return command.expectedCount();
    }

    ReceiptSubmissionCommand getCommand() {
        return command;
    }
}
