package cn.idev.excel.receipt.api.dto;

import java.util.ArrayList;
import java.util.List;
import javax.validation.Valid;
import javax.validation.constraints.Size;

public class MultiReceiptRequest {

    @Size(min = 1, message = "At least one business type is required")
    private List<@Valid BusinessTypeRequest> businessTypes = new ArrayList<>();

    private boolean zipArtifact = true;

    public List<BusinessTypeRequest> getBusinessTypes() {
        return businessTypes;
    }

    public void setBusinessTypes(List<BusinessTypeRequest> businessTypes) {
        if (businessTypes == null) {
            this.businessTypes = new ArrayList<>();
        } else {
            this.businessTypes = new ArrayList<>(businessTypes);
        }
    }

    public boolean isZipArtifact() {
        return zipArtifact;
    }

    public void setZipArtifact(boolean zipArtifact) {
        this.zipArtifact = zipArtifact;
    }
}
