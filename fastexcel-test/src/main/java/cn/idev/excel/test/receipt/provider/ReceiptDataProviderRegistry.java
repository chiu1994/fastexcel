package cn.idev.excel.test.receipt.provider;

import java.util.Collection;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import cn.idev.excel.test.receipt.ReceiptBusinessType;

/**
 * Registry/locator used by receipt generation to resolve providers per request.
 */
public class ReceiptDataProviderRegistry {

    private final Map<ReceiptBusinessType, ReceiptDataProvider> providers;

    public ReceiptDataProviderRegistry(List<ReceiptDataProvider> providers) {
        Objects.requireNonNull(providers, "providers must not be null");
        EnumMap<ReceiptBusinessType, ReceiptDataProvider> map = new EnumMap<>(ReceiptBusinessType.class);
        for (ReceiptDataProvider provider : providers) {
            ReceiptBusinessType type = provider.getBusinessType();
            if (map.putIfAbsent(type, provider) != null) {
                throw new IllegalStateException("Multiple receipt providers configured for " + type);
            }
        }
        this.providers = Collections.unmodifiableMap(map);
    }

    public ReceiptDataProvider getProvider(ReceiptBusinessType businessType) {
        ReceiptDataProvider provider = providers.get(businessType);
        if (provider == null) {
            throw new ReceiptDataProviderException("No receipt data provider registered for " + businessType);
        }
        return provider;
    }

    public Map<ReceiptBusinessType, ReceiptDataProvider> getProviders(Collection<ReceiptBusinessType> requestedTypes) {
        EnumMap<ReceiptBusinessType, ReceiptDataProvider> resolved = new EnumMap<>(ReceiptBusinessType.class);
        for (ReceiptBusinessType type : requestedTypes) {
            resolved.put(type, getProvider(type));
        }
        return Collections.unmodifiableMap(resolved);
    }

    public Map<ReceiptBusinessType, ReceiptDataProvider> getAllProviders() {
        return providers;
    }
}
