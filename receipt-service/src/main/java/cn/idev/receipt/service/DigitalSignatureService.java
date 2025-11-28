package cn.idev.receipt.service;

import cn.idev.receipt.model.ReceiptTypeRequest;

public interface DigitalSignatureService {

    byte[] sign(byte[] content, ReceiptTypeRequest typeRequest);
}
