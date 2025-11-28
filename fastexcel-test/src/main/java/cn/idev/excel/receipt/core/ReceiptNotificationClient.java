package cn.idev.excel.receipt.core;

import cn.idev.excel.receipt.core.model.ReceiptResponse;

public interface ReceiptNotificationClient {

    void notifyAsync(ReceiptResponse response);
}
