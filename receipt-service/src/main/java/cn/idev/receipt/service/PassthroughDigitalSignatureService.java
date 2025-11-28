package cn.idev.receipt.service;

import org.springframework.stereotype.Component;

import cn.idev.receipt.model.ReceiptTypeRequest;

@Component
public class PassthroughDigitalSignatureService implements DigitalSignatureService {

    @Override
    public byte[] sign(byte[] content, ReceiptTypeRequest typeRequest) {
        return content;
    }
}
