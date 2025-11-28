package cn.idev.excel.test.core.receipt;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import cn.idev.excel.test.receipt.ReceiptBusinessType;
import cn.idev.excel.test.receipt.ReceiptQueryContext;
import cn.idev.excel.test.receipt.ReceiptSourceRecord;
import cn.idev.excel.test.receipt.provider.ReceiptDataProvider;
import cn.idev.excel.test.receipt.provider.ReceiptDataProviderException;
import cn.idev.excel.test.receipt.provider.ReceiptDataProviderRegistry;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for the registry class that locates providers by business type.
 */
class ReceiptDataProviderRegistryTest {

    @Test
    void resolvesProvidersByType() {
        ReceiptDataProvider payout = new StubProvider(ReceiptBusinessType.PAYOUT);
        ReceiptDataProvider agreement = new StubProvider(ReceiptBusinessType.COLLECTION_AGREEMENT);
        ReceiptDataProvider registryProvider = new StubProvider(ReceiptBusinessType.COLLECTION_PAYMENT);
        ReceiptDataProvider quick = new StubProvider(ReceiptBusinessType.COLLECTION_QUICK);

        ReceiptDataProviderRegistry registry = new ReceiptDataProviderRegistry(
            Arrays.asList(payout, agreement, registryProvider, quick));

        Assertions.assertEquals(payout, registry.getProvider(ReceiptBusinessType.PAYOUT));
        Map<ReceiptBusinessType, ReceiptDataProvider> subset = registry.getProviders(
            Arrays.asList(ReceiptBusinessType.COLLECTION_AGREEMENT, ReceiptBusinessType.COLLECTION_QUICK));
        Assertions.assertEquals(2, subset.size());
        Assertions.assertEquals(agreement, subset.get(ReceiptBusinessType.COLLECTION_AGREEMENT));
        Assertions.assertEquals(quick, subset.get(ReceiptBusinessType.COLLECTION_QUICK));
    }

    @Test
    void missingProviderThrows() {
        ReceiptDataProvider payout = new StubProvider(ReceiptBusinessType.PAYOUT);
        ReceiptDataProviderRegistry registry = new ReceiptDataProviderRegistry(Collections.singletonList(payout));
        Assertions.assertThrows(ReceiptDataProviderException.class,
            () -> registry.getProvider(ReceiptBusinessType.COLLECTION_PAYMENT));
    }

    @Test
    void duplicateProvidersRejected() {
        ReceiptDataProvider payoutOne = new StubProvider(ReceiptBusinessType.PAYOUT);
        ReceiptDataProvider payoutTwo = new StubProvider(ReceiptBusinessType.PAYOUT);
        List<ReceiptDataProvider> providers = Arrays.asList(payoutOne, payoutTwo);
        Assertions.assertThrows(IllegalStateException.class, () -> new ReceiptDataProviderRegistry(providers));
    }

    private static final class StubProvider implements ReceiptDataProvider {
        private final ReceiptBusinessType businessType;

        private StubProvider(ReceiptBusinessType businessType) {
            this.businessType = businessType;
        }

        @Override
        public ReceiptBusinessType getBusinessType() {
            return businessType;
        }

        @Override
        public List<ReceiptSourceRecord> fetch(ReceiptQueryContext context) {
            return Collections.emptyList();
        }
    }
}
