package cn.idev.excel.receipt.core;

import cn.idev.excel.receipt.core.model.ReceiptResponse;
import java.util.concurrent.CompletableFuture;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class LoggingReceiptNotificationClient implements ReceiptNotificationClient {

    private static final Logger LOGGER = LoggerFactory.getLogger(LoggingReceiptNotificationClient.class);

    @Override
    public void notifyAsync(ReceiptResponse response) {
        CompletableFuture.runAsync(() -> LOGGER.info("Receipt {} status {}", response.getRequestHash(), response.getStatus()));
    }
}
