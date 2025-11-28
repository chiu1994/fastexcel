package cn.idev.excel.receipt.api;

import cn.idev.excel.receipt.api.dto.ReceiptErrorResponse;
import cn.idev.excel.receipt.core.exception.ReceiptArtifactNotReadyException;
import cn.idev.excel.receipt.core.exception.ReceiptNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(assignableTypes = ReceiptController.class)
public class ReceiptErrorHandler {

    @ExceptionHandler(ReceiptNotFoundException.class)
    public ResponseEntity<ReceiptErrorResponse> handleNotFound(ReceiptNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
            .body(new ReceiptErrorResponse(ex.getMessage(), "RECEIPT_NOT_FOUND"));
    }

    @ExceptionHandler(ReceiptArtifactNotReadyException.class)
    public ResponseEntity<ReceiptErrorResponse> handleArtifactNotReady(ReceiptArtifactNotReadyException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
            .body(new ReceiptErrorResponse(ex.getMessage(), "RECEIPT_ARTIFACT_PENDING"));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ReceiptErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getFieldError() == null ? "Validation failed" : ex.getBindingResult().getFieldError().getDefaultMessage();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .body(new ReceiptErrorResponse(message, "VALIDATION_ERROR"));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ReceiptErrorResponse> handleGeneric(Exception ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(new ReceiptErrorResponse(ex.getMessage(), "SERVER_ERROR"));
    }
}
