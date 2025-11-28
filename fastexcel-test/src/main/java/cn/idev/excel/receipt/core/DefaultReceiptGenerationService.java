package cn.idev.excel.receipt.core;

import cn.idev.excel.receipt.api.dto.BusinessTypeRequest;
import cn.idev.excel.receipt.api.dto.MultiReceiptRequest;
import cn.idev.excel.receipt.api.dto.SingleReceiptRequest;
import cn.idev.excel.receipt.core.model.ReceiptResponse;
import cn.idev.excel.receipt.core.exception.ReceiptArtifactNotReadyException;
import cn.idev.excel.receipt.core.exception.ReceiptNotFoundException;
import cn.idev.excel.receipt.core.model.BusinessTypeSelection;
import cn.idev.excel.receipt.core.model.ReceiptArtifact;
import cn.idev.excel.receipt.core.model.ReceiptArtifactType;
import cn.idev.excel.receipt.core.model.ReceiptJobStatus;
import cn.idev.excel.receipt.core.model.ReceiptStatusSnapshot;
import cn.idev.excel.receipt.core.model.ReceiptSubmissionCommand;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

@Service
public class DefaultReceiptGenerationService implements ReceiptGenerationService {

    private final ReceiptDocumentService documentService;
    private final ReceiptHashGenerator hashGenerator;
    private final ReceiptNotificationClient notificationClient;
    private final ConcurrentMap<String, ReceiptCacheEntry> cache = new ConcurrentHashMap<>();

    public DefaultReceiptGenerationService(ReceiptDocumentService documentService,
                                           ReceiptHashGenerator hashGenerator,
                                           ReceiptNotificationClient notificationClient) {
        this.documentService = documentService;
        this.hashGenerator = hashGenerator;
        this.notificationClient = notificationClient;
    }

    @Override
    public ReceiptResponse submitSingle(SingleReceiptRequest request) {
        BusinessTypeSelection selection = toSelection(request.toBusinessTypeRequest());
        ReceiptSubmissionCommand command = new ReceiptSubmissionCommand(Collections.singletonList(selection), ReceiptArtifactType.PDF);
        return process(command);
    }

    @Override
    public ReceiptResponse submitMulti(MultiReceiptRequest request) {
        List<BusinessTypeSelection> selections = new ArrayList<>();
        if (!CollectionUtils.isEmpty(request.getBusinessTypes())) {
            for (BusinessTypeRequest businessTypeRequest : request.getBusinessTypes()) {
                selections.add(toSelection(businessTypeRequest));
            }
        }
        ReceiptArtifactType artifactType = request.isZipArtifact() ? ReceiptArtifactType.ZIP : ReceiptArtifactType.PDF;
        ReceiptSubmissionCommand command = new ReceiptSubmissionCommand(selections, artifactType);
        return process(command);
    }

    @Override
    public ReceiptResponse getStatus(String requestHash) {
        ReceiptCacheEntry entry = cache.get(requestHash);
        if (entry == null) {
            throw new ReceiptNotFoundException("No receipt request found for hash " + requestHash);
        }
        ReceiptStatusSnapshot snapshot = entry.snapshot(false);
        ReceiptResponse response = toResponse(snapshot, requestHash);
        notificationClient.notifyAsync(response);
        return response;
    }

    @Override
    public ReceiptArtifact getArtifact(String requestHash) {
        ReceiptCacheEntry entry = cache.get(requestHash);
        if (entry == null) {
            throw new ReceiptNotFoundException("No receipt request found for hash " + requestHash);
        }
        ReceiptArtifact artifact = entry.getArtifact();
        if (artifact == null) {
            throw new ReceiptArtifactNotReadyException("Artifact for " + requestHash + " is not ready yet");
        }
        return artifact;
    }

    private ReceiptResponse process(ReceiptSubmissionCommand command) {
        String hash = hashGenerator.hash(command);
        ReceiptCacheEntry existing = cache.get(hash);
        if (existing != null && existing.expectedCount() == command.expectedCount()) {
            ReceiptStatusSnapshot snapshot = existing.snapshot(true);
            ReceiptResponse cached = toResponse(snapshot, hash);
            notificationClient.notifyAsync(cached);
            return cached;
        }

        ReceiptCacheEntry entry = new ReceiptCacheEntry(command);
        entry.markProcessing();
        cache.put(hash, entry);
        try {
            ReceiptArtifact artifact = documentService.generate(command);
            entry.markSuccess(artifact);
        } catch (RuntimeException ex) {
            entry.markFailure();
        }
        ReceiptStatusSnapshot snapshot = entry.snapshot(false);
        ReceiptResponse response = toResponse(snapshot, hash);
        notificationClient.notifyAsync(response);
        return response;
    }

    private BusinessTypeSelection toSelection(BusinessTypeRequest dto) {
        Map<String, String> filters = dto.getFilters();
        return new BusinessTypeSelection(dto.getBusinessType(), filters);
    }

    private ReceiptResponse toResponse(ReceiptStatusSnapshot snapshot, String hash) {
        String downloadUrl = snapshot.isArtifactReady() ? "/api/receipts/" + hash + "/artifact" : null;
        int totalCount = snapshot.getTotalCount();
        int successCount = snapshot.getSuccessCount();
        int failureCount = snapshot.getFailureCount();
        Instant updatedAt = snapshot.getLastUpdatedAt();
        ReceiptJobStatus status = snapshot.getStatus();
        return new ReceiptResponse(hash, status, totalCount, successCount, failureCount, snapshot.isCacheHit(), downloadUrl, updatedAt);
    }
}
