package cn.idev.receipt.provider;

import cn.idev.receipt.model.ReceiptGenerationRequest;
import cn.idev.receipt.model.ReceiptTypeRequest;

public interface ReceiptDataProvider {

    boolean supports(String businessType);

    ReceiptDataBatch fetch(ReceiptGenerationRequest request, ReceiptTypeRequest typeRequest);
}
