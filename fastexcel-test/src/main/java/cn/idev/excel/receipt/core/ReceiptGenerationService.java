package cn.idev.excel.receipt.core;

import cn.idev.excel.receipt.api.dto.MultiReceiptRequest;
import cn.idev.excel.receipt.api.dto.SingleReceiptRequest;
import cn.idev.excel.receipt.core.model.ReceiptResponse;
import cn.idev.excel.receipt.core.exception.ReceiptArtifactNotReadyException;
import cn.idev.excel.receipt.core.exception.ReceiptNotFoundException;
import cn.idev.excel.receipt.core.model.ReceiptArtifact;

public interface ReceiptGenerationService {

    ReceiptResponse submitSingle(SingleReceiptRequest request);

    ReceiptResponse submitMulti(MultiReceiptRequest request);

    ReceiptResponse getStatus(String requestHash) throws ReceiptNotFoundException;

    ReceiptArtifact getArtifact(String requestHash) throws ReceiptNotFoundException, ReceiptArtifactNotReadyException;
}
