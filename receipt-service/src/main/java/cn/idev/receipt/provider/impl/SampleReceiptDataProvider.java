package cn.idev.receipt.provider.impl;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

import cn.idev.receipt.model.ReceiptGenerationRequest;
import cn.idev.receipt.model.ReceiptTypeRequest;
import cn.idev.receipt.provider.ReceiptDataBatch;
import cn.idev.receipt.provider.ReceiptDataProvider;
import cn.idev.receipt.provider.ReceiptDataRecord;

@Component
public class SampleReceiptDataProvider implements ReceiptDataProvider {

    @Override
    public boolean supports(String businessType) {
        if (businessType == null) {
            return true;
        }
        return "sample".equalsIgnoreCase(businessType) || businessType.toLowerCase().startsWith("sample-");
    }

    @Override
    public ReceiptDataBatch fetch(ReceiptGenerationRequest request, ReceiptTypeRequest typeRequest) {
        int count = Math.max(1, typeRequest.getExpectedCount());
        List<ReceiptDataRecord> records = new ArrayList<>();
        for (int index = 0; index < count; index++) {
            String suffix = String.valueOf(index + 1);
            String recordId = (typeRequest.getBusinessType() == null ? "sample" : typeRequest.getBusinessType().toLowerCase()) + "-" + suffix;
            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("tenantId", request.getTenantId());
            payload.put("requestId", request.getRequestId());
            payload.put("businessType", typeRequest.getBusinessType());
            payload.put("ordinal", index + 1);
            payload.putAll(request.getAttributes());
            payload.putAll(typeRequest.getParameters());
            records.add(new ReceiptDataRecord(recordId, payload));
        }
        return new ReceiptDataBatch(records);
    }
}
