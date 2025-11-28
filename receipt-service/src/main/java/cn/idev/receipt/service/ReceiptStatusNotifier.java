package cn.idev.receipt.service;

import cn.idev.receipt.model.ReceiptCacheEntry;

public interface ReceiptStatusNotifier {

    void notifySuccess(ReceiptCacheEntry entry);

    void notifyFailure(ReceiptCacheEntry entry);
}
