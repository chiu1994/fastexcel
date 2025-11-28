package cn.idev.receipt.model;

import java.util.LinkedHashMap;
import java.util.Map;

public class ReceiptTypeRequest {

    private String businessType;
    private int expectedCount = 1;
    private Map<String, Object> parameters = new LinkedHashMap<>();
    private String template;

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

    public Map<String, Object> getParameters() {
        if (parameters == null) {
            parameters = new LinkedHashMap<>();
        }
        return parameters;
    }

    public void setParameters(Map<String, Object> parameters) {
        this.parameters = parameters == null ? new LinkedHashMap<>() : new LinkedHashMap<>(parameters);
    }

    public String getTemplate() {
        return template;
    }

    public void setTemplate(String template) {
        this.template = template;
    }

    public void normalize() {
        if (businessType != null) {
            businessType = businessType.trim();
        }
        if (expectedCount < 1) {
            expectedCount = 1;
        }
        if (parameters == null) {
            parameters = new LinkedHashMap<>();
        }
    }
}
