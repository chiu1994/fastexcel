package cn.idev.excel.receipt.core.model;

import java.util.Collections;
import java.util.Map;
import java.util.TreeMap;

public class BusinessTypeSelection {

    private final String businessType;
    private final Map<String, String> filters;

    public BusinessTypeSelection(String businessType, Map<String, String> filters) {
        this.businessType = businessType;
        this.filters = filters == null ? Collections.<String, String>emptyMap() : Collections.unmodifiableMap(new TreeMap<>(filters));
    }

    public String getBusinessType() {
        return businessType;
    }

    public Map<String, String> getFilters() {
        return filters;
    }
}
