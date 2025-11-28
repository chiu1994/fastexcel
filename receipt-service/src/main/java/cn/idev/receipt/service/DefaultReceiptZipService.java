package cn.idev.receipt.service;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Clock;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import cn.idev.receipt.config.ReceiptProperties;
import cn.idev.receipt.exception.ReceiptGenerationException;
import cn.idev.receipt.model.ReceiptArtifact;

@Service
public class DefaultReceiptZipService implements ReceiptZipService {

    private final ReceiptProperties properties;
    private final Clock clock;

    public DefaultReceiptZipService(ReceiptProperties properties, Clock clock) {
        this.properties = properties;
        this.clock = clock;
    }

    @Override
    public ReceiptArtifact packageArtifacts(String requestHash, List<ReceiptArtifact> artifacts) {
        if (CollectionUtils.isEmpty(artifacts)) {
            throw new ReceiptGenerationException("Cannot package receipts because no artifacts were produced");
        }
        Path root = Paths.get(properties.getStorage().getRoot(), requestHash);
        try {
            Files.createDirectories(root);
            Path zipPath = root.resolve("receipts-" + requestHash + ".zip");
            try (OutputStream outputStream = Files.newOutputStream(zipPath);
                 ZipOutputStream zipOutputStream = new ZipOutputStream(outputStream)) {
                for (ReceiptArtifact artifact : artifacts) {
                    Path file = Paths.get(artifact.getAbsolutePath());
                    if (!Files.exists(file)) {
                        continue;
                    }
                    zipOutputStream.putNextEntry(new ZipEntry(artifact.getFileName()));
                    Files.copy(file, zipOutputStream);
                    zipOutputStream.closeEntry();
                }
            }
            long size = Files.size(zipPath);
            return new ReceiptArtifact(zipPath.getFileName().toString(), zipPath.toAbsolutePath().toString(), size, "application/zip", clock.instant());
        } catch (IOException ex) {
            throw new ReceiptGenerationException("Unable to package receipts for request " + requestHash, ex);
        }
    }
}
