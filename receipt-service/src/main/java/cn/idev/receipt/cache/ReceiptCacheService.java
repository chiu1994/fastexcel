package cn.idev.receipt.cache;

import java.util.Optional;

import cn.idev.receipt.model.ReceiptCacheEntry;
import cn.idev.receipt.model.ReceiptGenerationRequest;

public interface ReceiptCacheService {

    String buildRequestHash(ReceiptGenerationRequest request);

    Optional<ReceiptCacheEntry> find(String requestHash);

    ReceiptCacheEntry save(ReceiptCacheEntry entry);

    boolean isFulfilledByCache(ReceiptCacheEntry entry, ReceiptGenerationRequest request);
}
