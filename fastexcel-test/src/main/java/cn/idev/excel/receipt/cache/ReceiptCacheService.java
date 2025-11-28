package cn.idev.excel.receipt.cache;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import java.time.Instant;
import java.util.Optional;

@Service
@Transactional
public class ReceiptCacheService {

    private final ReceiptRequestCacheRepository repository;

    public ReceiptCacheService(ReceiptRequestCacheRepository repository) {
        this.repository = repository;
    }

    /**
     * Load an existing cache entry or create a new one when the hash is not yet tracked.
     * The raw request payload is stored for reproducibility and the expected total is set/updated.
     */
    public ReceiptRequestCacheDto loadOrCreate(String requestHash, String rawRequestPayload, long expectedTotal) {
        Assert.hasText(requestHash, "requestHash must not be empty");
        Assert.notNull(rawRequestPayload, "rawRequestPayload must not be null");
        Assert.isTrue(expectedTotal >= 0, "expectedTotal must be zero or greater");

        ReceiptRequestCache cache = repository.findByRequestHash(requestHash)
                .orElseGet(() -> new ReceiptRequestCache(requestHash));
        cache.setRawRequestPayload(rawRequestPayload);
        cache.setExpectedTotal(expectedTotal);
        if (cache.getStatus() == null) {
            cache.setStatus(ReceiptRequestStatus.PENDING);
        }
        return ReceiptRequestCacheDto.fromEntity(repository.save(cache));
    }

    @Transactional(readOnly = true)
    public Optional<ReceiptRequestCacheDto> find(String requestHash) {
        Assert.hasText(requestHash, "requestHash must not be empty");
        return repository.findByRequestHash(requestHash).map(ReceiptRequestCacheDto::fromEntity);
    }

    public ReceiptRequestCacheDto incrementSuccess(String requestHash, long delta) {
        Assert.hasText(requestHash, "requestHash must not be empty");
        Assert.isTrue(delta > 0, "delta must be greater than zero");
        ReceiptRequestCache cache = requireCache(requestHash);
        cache.incrementSuccess(delta);
        transitionToProcessing(cache);
        return ReceiptRequestCacheDto.fromEntity(repository.save(cache));
    }

    public ReceiptRequestCacheDto incrementFailure(String requestHash, long delta) {
        Assert.hasText(requestHash, "requestHash must not be empty");
        Assert.isTrue(delta > 0, "delta must be greater than zero");
        ReceiptRequestCache cache = requireCache(requestHash);
        cache.incrementFailure(delta);
        transitionToProcessing(cache);
        return ReceiptRequestCacheDto.fromEntity(repository.save(cache));
    }

    public ReceiptRequestCacheDto markCompleted(String requestHash, String artifactReference, String artifactChecksum) {
        Assert.hasText(requestHash, "requestHash must not be empty");
        ReceiptRequestCache cache = requireCache(requestHash);
        cache.setStatus(ReceiptRequestStatus.COMPLETED);
        cache.setArtifactReference(artifactReference);
        cache.setArtifactChecksum(artifactChecksum);
        cache.setCompletedAt(Instant.now());
        return ReceiptRequestCacheDto.fromEntity(repository.save(cache));
    }

    @Transactional(readOnly = true)
    public Optional<ReceiptRequestCacheDto> describe(String requestHash, long currentDataVolume) {
        Assert.hasText(requestHash, "requestHash must not be empty");
        Assert.isTrue(currentDataVolume >= 0, "currentDataVolume must be zero or greater");
        return repository.findByRequestHash(requestHash)
                .map(cache -> ReceiptRequestCacheDto.fromEntity(cache)
                        .withRegenerationRequired(cache.needsRegeneration(currentDataVolume)));
    }

    @Transactional(readOnly = true)
    public boolean needsRegeneration(String requestHash, long currentDataVolume) {
        Assert.hasText(requestHash, "requestHash must not be empty");
        Assert.isTrue(currentDataVolume >= 0, "currentDataVolume must be zero or greater");
        return repository.findByRequestHash(requestHash)
                .map(cache -> cache.needsRegeneration(currentDataVolume))
                .orElse(true);
    }

    private ReceiptRequestCache requireCache(String requestHash) {
        return repository.findByRequestHash(requestHash)
                .orElseThrow(() -> new IllegalArgumentException("No cache entry exists for hash " + requestHash));
    }

    private void transitionToProcessing(ReceiptRequestCache cache) {
        if (cache.getStatus() == ReceiptRequestStatus.PENDING) {
            cache.setStatus(ReceiptRequestStatus.PROCESSING);
        }
    }
}
