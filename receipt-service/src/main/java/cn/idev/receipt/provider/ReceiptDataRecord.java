package cn.idev.receipt.provider;

import java.util.LinkedHashMap;
import java.util.Map;

public class ReceiptDataRecord {

    private final String recordId;
    private final Map<String, Object> payload;

    public ReceiptDataRecord(String recordId, Map<String, Object> payload) {
        this.recordId = recordId;
        this.payload = payload == null ? new LinkedHashMap<>() : new LinkedHashMap<>(payload);
    }

    public String getRecordId() {
        return recordId;
    }

    public Map<String, Object> getPayload() {
        return payload;
    }
}
