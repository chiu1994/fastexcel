package cn.idev.receipt.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import cn.idev.receipt.model.ReceiptCacheEntry;

@Component
public class LoggingReceiptStatusNotifier implements ReceiptStatusNotifier {

    private static final Logger LOGGER = LoggerFactory.getLogger(LoggingReceiptStatusNotifier.class);

    @Override
    public void notifySuccess(ReceiptCacheEntry entry) {
        LOGGER.info("Receipt generation completed: hash={}, successCount={}, failureCount={}",
                entry.getRequestHash(), entry.totalSuccessCount(), entry.totalFailureCount());
    }

    @Override
    public void notifyFailure(ReceiptCacheEntry entry) {
        LOGGER.warn("Receipt generation failed: hash={}, message={}",
                entry.getRequestHash(), entry.getMessage());
    }
}
