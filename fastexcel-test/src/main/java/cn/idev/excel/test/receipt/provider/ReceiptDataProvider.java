package cn.idev.excel.test.receipt.provider;

import java.util.List;

import cn.idev.excel.test.receipt.ReceiptBusinessType;
import cn.idev.excel.test.receipt.ReceiptQueryContext;
import cn.idev.excel.test.receipt.ReceiptSourceRecord;

/**
 * Strategy abstraction for fetching receipt data for a given business type.
 */
public interface ReceiptDataProvider {

    ReceiptBusinessType getBusinessType();

    List<ReceiptSourceRecord> fetch(ReceiptQueryContext context);

    default List<ReceiptSourceRecord> requireData(List<ReceiptSourceRecord> records, ReceiptQueryContext context) {
        if (records == null || records.isEmpty()) {
            throw new ReceiptDataProviderException("No receipt data returned for " + getBusinessType()
                + " using context " + context);
        }
        return records;
    }
}
