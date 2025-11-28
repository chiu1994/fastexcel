package cn.idev.excel.receipt.api.dto;

import java.util.LinkedHashMap;
import java.util.Map;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;

public class BusinessTypeRequest {

    @NotBlank
    private String businessType;

    @NotEmpty
    private Map<@NotBlank String, @NotBlank String> filters = new LinkedHashMap<>();

    public String getBusinessType() {
        return businessType;
    }

    public void setBusinessType(String businessType) {
        this.businessType = businessType;
    }

    public Map<String, String> getFilters() {
        return filters;
    }

    public void setFilters(Map<String, String> filters) {
        if (filters == null) {
            this.filters = new LinkedHashMap<>();
        } else {
            this.filters = new LinkedHashMap<>(filters);
        }
    }
}
