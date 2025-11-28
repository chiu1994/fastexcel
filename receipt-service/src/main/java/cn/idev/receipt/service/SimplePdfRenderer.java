package cn.idev.receipt.service;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import cn.idev.receipt.model.ReceiptTypeRequest;
import cn.idev.receipt.provider.ReceiptDataRecord;

@Component
public class SimplePdfRenderer implements PdfRenderer {

    @Override
    public byte[] render(String requestHash, ReceiptTypeRequest typeRequest, ReceiptDataRecord record) {
        StringBuilder builder = new StringBuilder();
        builder.append("RECEIPT DOCUMENT\n");
        builder.append("Request Hash: ").append(requestHash).append('\n');
        builder.append("Business Type: ").append(typeRequest.getBusinessType()).append('\n');
        builder.append("Template: ").append(typeRequest.getTemplate()).append('\n');
        builder.append("Record ID: ").append(record.getRecordId()).append('\n');
        builder.append("Generated At: ").append(Instant.now()).append('\n');
        builder.append("Payload:\n");
        builder.append(record.getPayload().entrySet().stream()
                .map(this::formatEntry)
                .collect(Collectors.joining("\n")));
        builder.append('\n');
        return builder.toString().getBytes(StandardCharsets.UTF_8);
    }

    private String formatEntry(Map.Entry<String, Object> entry) {
        return " - " + entry.getKey() + ": " + entry.getValue();
    }
}
