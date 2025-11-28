package cn.idev.excel.receipt.api.dto;

import java.time.Instant;

public class ReceiptErrorResponse {

    private final String message;
    private final String code;
    private final Instant timestamp = Instant.now();

    public ReceiptErrorResponse(String message, String code) {
        this.message = message;
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public String getCode() {
        return code;
    }

    public Instant getTimestamp() {
        return timestamp;
    }
}
