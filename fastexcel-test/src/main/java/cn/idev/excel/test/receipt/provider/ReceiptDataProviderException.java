package cn.idev.excel.test.receipt.provider;

/**
 * Signals data retrieval failures so callers can capture the error state.
 */
public class ReceiptDataProviderException extends RuntimeException {

    public ReceiptDataProviderException(String message) {
        super(message);
    }

    public ReceiptDataProviderException(String message, Throwable cause) {
        super(message, cause);
    }
}
