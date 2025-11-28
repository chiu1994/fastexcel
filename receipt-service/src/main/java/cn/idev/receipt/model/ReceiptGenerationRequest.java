package cn.idev.receipt.model;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ReceiptGenerationRequest {

    private String tenantId;
    private String requestId;
    private String requester;
    private List<ReceiptTypeRequest> businessTypes = new ArrayList<>();
    private Map<String, Object> attributes = new LinkedHashMap<>();

    public String getTenantId() {
        return tenantId;
    }

    public void setTenantId(String tenantId) {
        this.tenantId = tenantId;
    }

    public String getRequestId() {
        return requestId;
    }

    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }

    public String getRequester() {
        return requester;
    }

    public void setRequester(String requester) {
        this.requester = requester;
    }

    public List<ReceiptTypeRequest> getBusinessTypes() {
        if (businessTypes == null) {
            businessTypes = new ArrayList<>();
        }
        return businessTypes;
    }

    public void setBusinessTypes(List<ReceiptTypeRequest> businessTypes) {
        this.businessTypes = businessTypes == null ? new ArrayList<>() : new ArrayList<>(businessTypes);
    }

    public Map<String, Object> getAttributes() {
        if (attributes == null) {
            attributes = new LinkedHashMap<>();
        }
        return attributes;
    }

    public void setAttributes(Map<String, Object> attributes) {
        this.attributes = attributes == null ? new LinkedHashMap<>() : new LinkedHashMap<>(attributes);
    }

    public boolean isMultiType() {
        return getBusinessTypes().size() > 1;
    }

    public int totalExpectedCount() {
        return getBusinessTypes().stream().mapToInt(ReceiptTypeRequest::getExpectedCount).sum();
    }

    public void normalize() {
        getBusinessTypes().forEach(ReceiptTypeRequest::normalize);
        if (tenantId != null) {
            tenantId = tenantId.trim();
        }
        if (requester != null) {
            requester = requester.trim();
        }
        if (requestId != null) {
            requestId = requestId.trim();
        }
        if (attributes == null) {
            attributes = new LinkedHashMap<>();
        }
    }
}
