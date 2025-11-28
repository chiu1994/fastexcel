package cn.idev.receipt.provider;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ReceiptDataBatch {

    private final List<ReceiptDataRecord> records = new ArrayList<>();

    public ReceiptDataBatch(List<ReceiptDataRecord> source) {
        if (source != null) {
            records.addAll(source);
        }
    }

    public List<ReceiptDataRecord> getRecords() {
        return Collections.unmodifiableList(records);
    }

    public boolean isEmpty() {
        return records.isEmpty();
    }
}
