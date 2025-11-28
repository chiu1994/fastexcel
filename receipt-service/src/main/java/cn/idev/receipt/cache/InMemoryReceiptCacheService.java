package cn.idev.receipt.cache;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.Base64;
import java.util.Comparator;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import org.springframework.stereotype.Service;

import cn.idev.receipt.model.ReceiptCacheEntry;
import cn.idev.receipt.model.ReceiptGenerationRequest;
import cn.idev.receipt.model.ReceiptGenerationStatus;
import cn.idev.receipt.model.ReceiptTypeRequest;
import cn.idev.receipt.model.ReceiptTypeResult;

@Service
public class InMemoryReceiptCacheService implements ReceiptCacheService {

    private final ConcurrentMap<String, ReceiptCacheEntry> store = new ConcurrentHashMap<>();

    @Override
    public String buildRequestHash(ReceiptGenerationRequest request) {
        String canonical = canonicalize(request);
        MessageDigest digest;
        try {
            digest = MessageDigest.getInstance("SHA-256");
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Missing SHA-256 algorithm", e);
        }
        byte[] hashed = digest.digest(canonical.getBytes(StandardCharsets.UTF_8));
        return Base64.getUrlEncoder().withoutPadding().encodeToString(hashed);
    }

    @Override
    public Optional<ReceiptCacheEntry> find(String requestHash) {
        if (requestHash == null) {
            return Optional.empty();
        }
        ReceiptCacheEntry entry = store.get(requestHash);
        return Optional.ofNullable(entry).map(ReceiptCacheEntry::copy);
    }

    @Override
    public ReceiptCacheEntry save(ReceiptCacheEntry entry) {
        if (entry == null || entry.getRequestHash() == null) {
            return null;
        }
        ReceiptCacheEntry toStore = entry.copy();
        Instant now = Instant.now();
        if (toStore.getCreatedAt() == null) {
            toStore.setCreatedAt(now);
        }
        if (toStore.getUpdatedAt() == null) {
            toStore.setUpdatedAt(now);
        }
        store.put(toStore.getRequestHash(), toStore);
        return toStore.copy();
    }

    @Override
    public boolean isFulfilledByCache(ReceiptCacheEntry entry, ReceiptGenerationRequest request) {
        if (entry == null || request == null) {
            return false;
        }
        if (entry.getStatus() != ReceiptGenerationStatus.COMPLETED) {
            return false;
        }
        Map<String, ReceiptTypeResult> resultMap = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        for (ReceiptTypeResult result : entry.getTypeResults()) {
            if (result.getBusinessType() != null) {
                resultMap.put(result.getBusinessType(), result);
            }
        }
        for (ReceiptTypeRequest typeRequest : request.getBusinessTypes()) {
            ReceiptTypeResult result = resultMap.get(typeRequest.getBusinessType());
            if (result == null) {
                return false;
            }
            if (result.getSuccessCount() < typeRequest.getExpectedCount()) {
                return false;
            }
        }
        return true;
    }

    private String canonicalize(ReceiptGenerationRequest request) {
        StringBuilder builder = new StringBuilder();
        builder.append(safe(request.getTenantId())).append('|');
        builder.append(safe(request.getRequestId())).append('|');
        builder.append(safe(request.getRequester())).append('|');
        Map<String, Object> attributes = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        attributes.putAll(request.getAttributes());
        attributes.forEach((k, v) -> builder.append(k).append('=').append(safe(v)).append(';'));
        builder.append('|');
        request.getBusinessTypes().stream()
                .sorted(Comparator.comparing(ReceiptTypeRequest::getBusinessType, String.CASE_INSENSITIVE_ORDER))
                .forEach(type -> {
                    builder.append(type.getBusinessType()).append(':').append(type.getExpectedCount()).append('|');
                    Map<String, Object> params = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
                    params.putAll(type.getParameters());
                    params.forEach((k, v) -> builder.append(k).append('=').append(safe(v)).append(';'));
                    builder.append('|');
                });
        return builder.toString();
    }

    private String safe(Object value) {
        return value == null ? "" : String.valueOf(value).trim();
    }
}
