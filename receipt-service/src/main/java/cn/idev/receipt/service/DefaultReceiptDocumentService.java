package cn.idev.receipt.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.Clock;

import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import cn.idev.receipt.config.ReceiptProperties;
import cn.idev.receipt.exception.ReceiptGenerationException;
import cn.idev.receipt.model.ReceiptArtifact;
import cn.idev.receipt.model.ReceiptTypeRequest;
import cn.idev.receipt.provider.ReceiptDataRecord;

@Service
public class DefaultReceiptDocumentService implements ReceiptDocumentService {

    private final PdfRenderer pdfRenderer;
    private final DigitalSignatureService digitalSignatureService;
    private final ReceiptProperties properties;
    private final Clock clock;

    public DefaultReceiptDocumentService(PdfRenderer pdfRenderer,
                                         DigitalSignatureService digitalSignatureService,
                                         ReceiptProperties properties,
                                         Clock clock) {
        this.pdfRenderer = pdfRenderer;
        this.digitalSignatureService = digitalSignatureService;
        this.properties = properties;
        this.clock = clock;
    }

    @Override
    public ReceiptArtifact createDocument(String requestHash, ReceiptTypeRequest typeRequest, ReceiptDataRecord record) {
        try {
            byte[] content = pdfRenderer.render(requestHash, typeRequest, record);
            byte[] signed = digitalSignatureService.sign(content, typeRequest);
            Path root = Paths.get(properties.getStorage().getRoot(), requestHash);
            Path typeDirectory = root.resolve(sanitize(typeRequest.getBusinessType()));
            Files.createDirectories(typeDirectory);
            String name = sanitize(record.getRecordId()) + ".pdf";
            Path file = ensureUniqueFile(typeDirectory, name);
            Files.write(file, signed, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
            long size = Files.size(file);
            return new ReceiptArtifact(name, file.toAbsolutePath().toString(), size, "application/pdf", clock.instant());
        } catch (IOException ex) {
            throw new ReceiptGenerationException("Unable to create receipt document for type " + typeRequest.getBusinessType(), ex);
        }
    }

    private Path ensureUniqueFile(Path directory, String fileName) throws IOException {
        Path candidate = directory.resolve(fileName);
        if (!Files.exists(candidate)) {
            return candidate;
        }
        String baseName = fileName.endsWith(".pdf") ? fileName.substring(0, fileName.length() - 4) : fileName;
        String uniqueName = baseName + "-" + System.nanoTime() + ".pdf";
        return directory.resolve(uniqueName);
    }

    private String sanitize(String source) {
        if (!StringUtils.hasText(source)) {
            return "receipt";
        }
        return source.replaceAll("[^a-zA-Z0-9-_]", "-").toLowerCase();
    }
}
