package cn.idev.excel.test.core.receipt;

import cn.idev.excel.receipt.cache.ReceiptCacheService;
import cn.idev.excel.receipt.cache.ReceiptRequestCacheDto;
import cn.idev.excel.receipt.cache.ReceiptRequestCacheRepository;
import cn.idev.excel.receipt.cache.ReceiptRequestStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(classes = ReceiptCacheServiceTest.TestApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.NONE)
@ActiveProfiles("receipt-cache-test")
class ReceiptCacheServiceTest {

    private static final String RAW_REQUEST = "{\"filters\":[\"region\",\"year\"]}";

    @Autowired
    private ReceiptCacheService receiptCacheService;

    @Autowired
    private ReceiptRequestCacheRepository repository;

    @BeforeEach
    void clearData() {
        repository.deleteAll();
    }

    @Test
    void loadOrCreatePersistsPayloadAndExpectedTotals() {
        String hash = "cache-load";
        ReceiptRequestCacheDto created = receiptCacheService.loadOrCreate(hash, RAW_REQUEST, 5);
        assertEquals(hash, created.getRequestHash());
        assertEquals(RAW_REQUEST, created.getRawRequestPayload());
        assertEquals(5, created.getExpectedTotal());
        assertEquals(ReceiptRequestStatus.PENDING, created.getStatus());

        ReceiptRequestCacheDto updated = receiptCacheService.loadOrCreate(hash, RAW_REQUEST, 8);
        assertEquals(8, updated.getExpectedTotal());
        assertEquals(RAW_REQUEST, updated.getRawRequestPayload());
    }

    @Test
    void incrementsCountsAndMarksCompletion() {
        String hash = "cache-increments";
        receiptCacheService.loadOrCreate(hash, RAW_REQUEST, 4);
        receiptCacheService.incrementSuccess(hash, 2);
        receiptCacheService.incrementFailure(hash, 1);

        ReceiptRequestCacheDto inProgress = receiptCacheService.find(hash).orElseThrow(IllegalStateException::new);
        assertEquals(2, inProgress.getSuccessCount());
        assertEquals(1, inProgress.getFailureCount());
        assertEquals(ReceiptRequestStatus.PROCESSING, inProgress.getStatus());

        ReceiptRequestCacheDto completed = receiptCacheService.markCompleted(hash, "artifact-key", "checksum-value");
        assertEquals(ReceiptRequestStatus.COMPLETED, completed.getStatus());
        assertEquals("artifact-key", completed.getArtifactReference());
        assertEquals("checksum-value", completed.getArtifactChecksum());
        assertNotNull(completed.getCompletedAt());
    }

    @Test
    void regenerationFlagReflectsCurrentDataVolume() {
        String hash = "cache-regen";
        receiptCacheService.loadOrCreate(hash, RAW_REQUEST, 2);
        receiptCacheService.incrementSuccess(hash, 2);

        assertFalse(receiptCacheService.needsRegeneration(hash, 2));
        ReceiptRequestCacheDto aligned = receiptCacheService.describe(hash, 2).orElseThrow(IllegalStateException::new);
        assertFalse(aligned.isRegenerationRequired());

        assertTrue(receiptCacheService.needsRegeneration(hash, 5));
        ReceiptRequestCacheDto mismatch = receiptCacheService.describe(hash, 5).orElseThrow(IllegalStateException::new);
        assertTrue(mismatch.isRegenerationRequired());
    }

    @Test
    void missingCacheRequiresRegeneration() {
        assertTrue(receiptCacheService.needsRegeneration("missing", 0));
        assertTrue(receiptCacheService.describe("missing", 0).isEmpty());
    }

    @SpringBootApplication(scanBasePackages = "cn.idev.excel")
    @EntityScan(basePackages = "cn.idev.excel.receipt.cache")
    @EnableJpaRepositories(basePackages = "cn.idev.excel.receipt.cache")
    static class TestApplication {
    }
}
