package cn.idev.excel.receipt.api;

import cn.idev.excel.receipt.api.dto.MultiReceiptRequest;
import cn.idev.excel.receipt.api.dto.SingleReceiptRequest;
import cn.idev.excel.receipt.core.model.ReceiptResponse;
import cn.idev.excel.receipt.core.ReceiptGenerationService;
import cn.idev.excel.receipt.core.model.ReceiptArtifact;
import javax.validation.Valid;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/receipts")
public class ReceiptController {

    private final ReceiptGenerationService receiptGenerationService;

    public ReceiptController(ReceiptGenerationService receiptGenerationService) {
        this.receiptGenerationService = receiptGenerationService;
    }

    @PostMapping("/single")
    public ReceiptResponse submitSingle(@Valid @RequestBody SingleReceiptRequest request) {
        return receiptGenerationService.submitSingle(request);
    }

    @PostMapping("/multi")
    public ReceiptResponse submitMulti(@Valid @RequestBody MultiReceiptRequest request) {
        return receiptGenerationService.submitMulti(request);
    }

    @GetMapping("/{hash}")
    public ReceiptResponse getStatus(@PathVariable("hash") String hash) {
        return receiptGenerationService.getStatus(hash);
    }

    @GetMapping("/{hash}/artifact")
    public ResponseEntity<Resource> downloadArtifact(@PathVariable("hash") String hash) {
        ReceiptArtifact artifact = receiptGenerationService.getArtifact(hash);
        ByteArrayResource resource = new ByteArrayResource(artifact.getPayload());
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + artifact.getFilename() + "\"")
            .contentType(MediaType.parseMediaType(artifact.getMediaType()))
            .contentLength(artifact.getPayload().length)
            .body(resource);
    }
}
