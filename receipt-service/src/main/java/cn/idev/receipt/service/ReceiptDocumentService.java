package cn.idev.receipt.service;

import cn.idev.receipt.model.ReceiptArtifact;
import cn.idev.receipt.model.ReceiptTypeRequest;
import cn.idev.receipt.provider.ReceiptDataRecord;

public interface ReceiptDocumentService {

    ReceiptArtifact createDocument(String requestHash,
                                   ReceiptTypeRequest typeRequest,
                                   ReceiptDataRecord record);
}
