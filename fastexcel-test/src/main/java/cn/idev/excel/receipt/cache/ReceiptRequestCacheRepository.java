package cn.idev.excel.receipt.cache;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ReceiptRequestCacheRepository extends JpaRepository<ReceiptRequestCache, Long> {

    Optional<ReceiptRequestCache> findByRequestHash(String requestHash);

    boolean existsByRequestHash(String requestHash);
}
