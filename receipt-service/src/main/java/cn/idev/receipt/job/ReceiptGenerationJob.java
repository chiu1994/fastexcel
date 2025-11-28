package cn.idev.receipt.job;

import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import cn.idev.receipt.cache.ReceiptCacheService;
import cn.idev.receipt.exception.ReceiptDataValidationException;
import cn.idev.receipt.exception.ReceiptGenerationException;
import cn.idev.receipt.exception.ReceiptProviderMissingException;
import cn.idev.receipt.model.ReceiptArtifact;
import cn.idev.receipt.model.ReceiptCacheEntry;
import cn.idev.receipt.model.ReceiptGenerationRequest;
import cn.idev.receipt.model.ReceiptTypeRequest;
import cn.idev.receipt.model.ReceiptTypeResult;
import cn.idev.receipt.provider.ReceiptDataBatch;
import cn.idev.receipt.provider.ReceiptDataProvider;
import cn.idev.receipt.provider.ReceiptDataRecord;
import cn.idev.receipt.service.ReceiptDocumentService;
import cn.idev.receipt.service.ReceiptStatusNotifier;
import cn.idev.receipt.service.ReceiptZipService;

@Component
public class ReceiptGenerationJob {

    private static final Logger LOGGER = LoggerFactory.getLogger(ReceiptGenerationJob.class);

    private final ReceiptCacheService cacheService;
    private final List<ReceiptDataProvider> dataProviders;
    private final ReceiptDocumentService documentService;
    private final ReceiptZipService zipService;
    private final ReceiptStatusNotifier statusNotifier;
    private final Clock clock;

    public ReceiptGenerationJob(ReceiptCacheService cacheService,
                                List<ReceiptDataProvider> dataProviders,
                                ReceiptDocumentService documentService,
                                ReceiptZipService zipService,
                                ReceiptStatusNotifier statusNotifier,
                                Clock clock) {
        this.cacheService = cacheService;
        this.dataProviders = dataProviders == null ? Collections.emptyList() : dataProviders;
        this.documentService = documentService;
        this.zipService = zipService;
        this.statusNotifier = statusNotifier;
        this.clock = clock;
    }

    @Async("receiptTaskExecutor")
    public void generateAsync(ReceiptGenerationRequest request, String requestHash) {
        List<ReceiptTypeResult> results = new ArrayList<>();
        List<ReceiptArtifact> producedArtifacts = new ArrayList<>();
        try {
            for (ReceiptTypeRequest typeRequest : request.getBusinessTypes()) {
                ReceiptTypeResult typeResult = ReceiptTypeResult.fromRequest(typeRequest);
                try {
                    ReceiptDataProvider provider = resolveProvider(typeRequest.getBusinessType());
                    ReceiptDataBatch batch = provider.fetch(request, typeRequest);
                    validateBatch(typeRequest, batch);
                    for (ReceiptDataRecord record : batch.getRecords()) {
                        if (record == null) {
                            throw new ReceiptDataValidationException("Provider returned a null record for type " + typeRequest.getBusinessType());
                        }
                        ReceiptArtifact artifact = documentService.createDocument(requestHash, typeRequest, record);
                        typeResult.recordSuccess(artifact);
                        producedArtifacts.add(artifact);
                    }
                } catch (ReceiptGenerationException generationException) {
                    typeResult.recordFailure(generationException.getMessage());
                } catch (Exception ex) {
                    LOGGER.error("Failed to generate receipt for type {}", typeRequest.getBusinessType(), ex);
                    typeResult.recordFailure("Unexpected error: " + ex.getMessage());
                }
                typeResult.finalizeCounts();
                results.add(typeResult);
            }
            ReceiptArtifact bundle = buildBundleArtifact(request, requestHash, producedArtifacts);
            Instant completedAt = clock.instant();
            ReceiptCacheEntry completed = ReceiptCacheEntry.completed(requestHash, results, bundle, completedAt);
            mergeMetadata(requestHash, completed, completedAt);
            cacheService.save(completed);
            statusNotifier.notifySuccess(completed);
        } catch (Exception ex) {
            LOGGER.error("Receipt generation job failed for hash {}", requestHash, ex);
            Instant failedAt = clock.instant();
            ReceiptCacheEntry failed = ReceiptCacheEntry.failed(requestHash, results, ex.getMessage(), failedAt);
            mergeMetadata(requestHash, failed, failedAt);
            cacheService.save(failed);
            statusNotifier.notifyFailure(failed);
        }
    }

    private void mergeMetadata(String requestHash, ReceiptCacheEntry target, Instant updatedAt) {
        cacheService.find(requestHash).ifPresent(existing -> {
            if (existing.getCreatedAt() != null) {
                target.setCreatedAt(existing.getCreatedAt());
            }
            target.setMultiType(existing.isMultiType());
        });
        target.setUpdatedAt(updatedAt);
    }

    private ReceiptArtifact buildBundleArtifact(ReceiptGenerationRequest request,
                                                String requestHash,
                                                List<ReceiptArtifact> artifacts) {
        if (CollectionUtils.isEmpty(artifacts)) {
            return null;
        }
        if (request.isMultiType()) {
            return zipService.packageArtifacts(requestHash, artifacts);
        }
        return artifacts.get(0);
    }

    private ReceiptDataProvider resolveProvider(String businessType) {
        return dataProviders.stream()
                .filter(provider -> provider.supports(businessType))
                .findFirst()
                .orElseThrow(() -> new ReceiptProviderMissingException("No data provider registered for type " + businessType));
    }

    private void validateBatch(ReceiptTypeRequest request, ReceiptDataBatch batch) {
        if (batch == null || batch.isEmpty()) {
            throw new ReceiptDataValidationException("Provider returned no records for type " + request.getBusinessType());
        }
    }
}
