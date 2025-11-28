package cn.idev.excel.receipt.core;

import cn.idev.excel.receipt.core.model.ReceiptArtifact;
import cn.idev.excel.receipt.core.model.ReceiptSubmissionCommand;

public interface ReceiptDocumentService {

    ReceiptArtifact generate(ReceiptSubmissionCommand command);
}
