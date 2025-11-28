package cn.idev.receipt.service;

import java.util.List;

import cn.idev.receipt.model.ReceiptArtifact;

public interface ReceiptZipService {

    ReceiptArtifact packageArtifacts(String requestHash, List<ReceiptArtifact> artifacts);
}
