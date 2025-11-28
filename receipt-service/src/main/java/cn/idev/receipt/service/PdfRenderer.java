package cn.idev.receipt.service;

import cn.idev.receipt.model.ReceiptTypeRequest;
import cn.idev.receipt.provider.ReceiptDataRecord;

public interface PdfRenderer {

    byte[] render(String requestHash, ReceiptTypeRequest typeRequest, ReceiptDataRecord record);
}
