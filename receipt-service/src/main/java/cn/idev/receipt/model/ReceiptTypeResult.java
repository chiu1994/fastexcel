package cn.idev.receipt.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class ReceiptTypeResult {

    private String businessType;
    private int expectedCount;
    private int successCount;
    private int failureCount;
    private final List<String> messages = new ArrayList<>();
    private final List<ReceiptArtifact> artifacts = new ArrayList<>();

    public static ReceiptTypeResult fromRequest(ReceiptTypeRequest request) {
        ReceiptTypeResult result = new ReceiptTypeResult();
        result.setBusinessType(request.getBusinessType());
        result.setExpectedCount(request.getExpectedCount());
        return result;
    }

    public String getBusinessType() {
        return businessType;
    }

    public void setBusinessType(String businessType) {
        this.businessType = businessType;
    }

    public int getExpectedCount() {
        return expectedCount;
    }

    public void setExpectedCount(int expectedCount) {
        this.expectedCount = expectedCount;
    }

    public int getSuccessCount() {
        return successCount;
    }

    public int getFailureCount() {
        return failureCount;
    }

    public List<String> getMessages() {
        return messages;
    }

    public List<ReceiptArtifact> getArtifacts() {
        return artifacts;
    }

    public void recordSuccess(ReceiptArtifact artifact) {
        successCount++;
        if (artifact != null) {
            artifacts.add(artifact);
        }
    }

    public void recordFailure(String message) {
        failureCount++;
        if (message != null && !message.isEmpty()) {
            messages.add(message);
        }
    }

    public void finalizeCounts() {
        int impliedFailure = Math.max(0, expectedCount - successCount);
        failureCount = Math.max(failureCount, impliedFailure);
    }

    public ReceiptTypeResult copy() {
        ReceiptTypeResult copy = new ReceiptTypeResult();
        copy.businessType = this.businessType;
        copy.expectedCount = this.expectedCount;
        copy.successCount = this.successCount;
        copy.failureCount = this.failureCount;
        copy.messages.addAll(this.messages);
        copy.artifacts.addAll(this.artifacts);
        return copy;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ReceiptTypeResult)) {
            return false;
        }
        ReceiptTypeResult that = (ReceiptTypeResult) o;
        return Objects.equals(businessType, that.businessType);
    }

    @Override
    public int hashCode() {
        return Objects.hash(businessType);
    }
}
