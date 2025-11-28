package cn.idev.excel.receipt.core;

import cn.idev.excel.receipt.core.model.BusinessTypeSelection;
import cn.idev.excel.receipt.core.model.ReceiptArtifact;
import cn.idev.excel.receipt.core.model.ReceiptArtifactType;
import cn.idev.excel.receipt.core.model.ReceiptSubmissionCommand;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

@Component
public class DefaultReceiptDocumentService implements ReceiptDocumentService {

    @Override
    public ReceiptArtifact generate(ReceiptSubmissionCommand command) {
        if (command.getArtifactType() == ReceiptArtifactType.ZIP) {
            return generateZip(command);
        }
        return generatePdf(command);
    }

    private ReceiptArtifact generatePdf(ReceiptSubmissionCommand command) {
        StringBuilder builder = new StringBuilder();
        builder.append("Receipt generated at ").append(Instant.now()).append('\n');
        for (BusinessTypeSelection selection : command.getSelections()) {
            builder.append("Business: ").append(selection.getBusinessType()).append('\n');
            builder.append("Filters: ").append(selection.getFilters()).append('\n');
        }
        byte[] payload = builder.toString().getBytes(StandardCharsets.UTF_8);
        return new ReceiptArtifact(
            "receipt-" + command.expectedCount() + ".pdf",
            MediaType.APPLICATION_PDF_VALUE,
            payload
        );
    }

    private ReceiptArtifact generateZip(ReceiptSubmissionCommand command) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (ZipOutputStream zos = new ZipOutputStream(baos)) {
            int index = 1;
            for (BusinessTypeSelection selection : command.getSelections()) {
                ZipEntry entry = new ZipEntry(selection.getBusinessType() + "-" + index + ".txt");
                zos.putNextEntry(entry);
                String content = "Filters:" + selection.getFilters();
                zos.write(content.getBytes(StandardCharsets.UTF_8));
                zos.closeEntry();
                index++;
            }
        } catch (IOException ex) {
            throw new IllegalStateException("Unable to create zip artifact", ex);
        }

        return new ReceiptArtifact(
            "receipt-" + command.expectedCount() + ".zip",
            "application/zip",
            baos.toByteArray()
        );
    }
}
