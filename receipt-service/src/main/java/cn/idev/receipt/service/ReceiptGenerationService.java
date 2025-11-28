package cn.idev.receipt.service;

import java.time.Clock;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import cn.idev.receipt.cache.ReceiptCacheService;
import cn.idev.receipt.exception.ReceiptDataValidationException;
import cn.idev.receipt.model.ReceiptCacheEntry;
import cn.idev.receipt.model.ReceiptGenerationRequest;
import cn.idev.receipt.model.ReceiptGenerationSummary;
import cn.idev.receipt.model.ReceiptTypeRequest;
import cn.idev.receipt.job.ReceiptGenerationJob;

@Service
public class ReceiptGenerationService {

    private final ReceiptCacheService cacheService;
    private final ReceiptGenerationJob generationJob;
    private final Clock clock;

    public ReceiptGenerationService(ReceiptCacheService cacheService,
                                    ReceiptGenerationJob generationJob,
                                    Clock clock) {
        this.cacheService = cacheService;
        this.generationJob = generationJob;
        this.clock = clock;
    }

    public ReceiptGenerationSummary generate(ReceiptGenerationRequest request) {
        if (request == null) {
            throw new ReceiptDataValidationException("Request must not be null");
        }
        request.normalize();
        if (!StringUtils.hasText(request.getTenantId())) {
            throw new ReceiptDataValidationException("Tenant identifier is required");
        }
        if (CollectionUtils.isEmpty(request.getBusinessTypes())) {
            throw new ReceiptDataValidationException("At least one business type must be requested");
        }
        for (ReceiptTypeRequest typeRequest : request.getBusinessTypes()) {
            if (typeRequest == null) {
                throw new ReceiptDataValidationException("Business type details are required");
            }
            if (!StringUtils.hasText(typeRequest.getBusinessType())) {
                throw new ReceiptDataValidationException("Business type is missing");
            }
            if (typeRequest.getExpectedCount() < 1) {
                throw new ReceiptDataValidationException("Expected receipt count must be positive for type " + typeRequest.getBusinessType());
            }
        }

        String hash = cacheService.buildRequestHash(request);
        Optional<ReceiptCacheEntry> cached = cacheService.find(hash);
        if (cached.isPresent() && cacheService.isFulfilledByCache(cached.get(), request)) {
            return ReceiptGenerationSummary.fromCache(hash, cached.get());
        }

        ReceiptCacheEntry processingEntry = ReceiptCacheEntry.processing(hash, request, clock.instant());
        cacheService.save(processingEntry);
        generationJob.generateAsync(request, hash);
        return ReceiptGenerationSummary.accepted(hash, processingEntry);
    }
}
