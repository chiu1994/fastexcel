package cn.idev.excel.receipt.cache;

/**
 * Represents the lifecycle of a cached receipt request.
 */
public enum ReceiptRequestStatus {
    PENDING,
    PROCESSING,
    COMPLETED,
    FAILED;

    public boolean isTerminal() {
        return this == COMPLETED || this == FAILED;
    }
}
