package cn.idev.excel.test.receipt;

import java.time.LocalDate;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Encapsulates the shared filters used to fetch receipt source data across
 * provider implementations.
 */
public final class ReceiptQueryContext {

    private final ReceiptBusinessType businessType;
    private final String merchantId;
    private final LocalDate startDate;
    private final LocalDate endDate;
    private final Set<String> orderIds;
    private final Set<String> statementIds;
    private final Set<String> sourceIds;
    private final String currency;

    private ReceiptQueryContext(Builder builder) {
        this.businessType = Objects.requireNonNull(builder.businessType, "businessType must not be null");
        this.merchantId = builder.merchantId;
        this.startDate = builder.startDate;
        this.endDate = builder.endDate;
        this.orderIds = Collections.unmodifiableSet(new LinkedHashSet<>(builder.orderIds));
        this.statementIds = Collections.unmodifiableSet(new LinkedHashSet<>(builder.statementIds));
        this.sourceIds = Collections.unmodifiableSet(new LinkedHashSet<>(builder.sourceIds));
        this.currency = builder.currency;
    }

    public static Builder builder() {
        return new Builder();
    }

    public ReceiptBusinessType getBusinessType() {
        return businessType;
    }

    public String getMerchantId() {
        return merchantId;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public Set<String> getOrderIds() {
        return orderIds;
    }

    public Set<String> getStatementIds() {
        return statementIds;
    }

    public Set<String> getSourceIds() {
        return sourceIds;
    }

    public String getCurrency() {
        return currency;
    }

    public boolean hasOrderIds() {
        return !orderIds.isEmpty();
    }

    public boolean hasStatementIds() {
        return !statementIds.isEmpty();
    }

    public boolean hasSourceIds() {
        return !sourceIds.isEmpty();
    }

    @Override
    public String toString() {
        return "ReceiptQueryContext{" +
            "businessType=" + businessType +
            ", merchantId='" + merchantId + '\'' +
            ", startDate=" + startDate +
            ", endDate=" + endDate +
            ", orderIds=" + orderIds +
            ", statementIds=" + statementIds +
            ", sourceIds=" + sourceIds +
            ", currency='" + currency + '\'' +
            '}';
    }

    public static final class Builder {
        private ReceiptBusinessType businessType;
        private String merchantId;
        private LocalDate startDate;
        private LocalDate endDate;
        private Set<String> orderIds = new LinkedHashSet<>();
        private Set<String> statementIds = new LinkedHashSet<>();
        private Set<String> sourceIds = new LinkedHashSet<>();
        private String currency;

        private Builder() {
        }

        public Builder businessType(ReceiptBusinessType businessType) {
            this.businessType = businessType;
            return this;
        }

        public Builder merchantId(String merchantId) {
            this.merchantId = merchantId;
            return this;
        }

        public Builder startDate(LocalDate startDate) {
            this.startDate = startDate;
            return this;
        }

        public Builder endDate(LocalDate endDate) {
            this.endDate = endDate;
            return this;
        }

        public Builder orderIds(Set<String> orderIds) {
            if (orderIds != null) {
                this.orderIds.addAll(orderIds);
            }
            return this;
        }

        public Builder addOrderId(String orderId) {
            if (orderId != null) {
                this.orderIds.add(orderId);
            }
            return this;
        }

        public Builder statementIds(Set<String> statementIds) {
            if (statementIds != null) {
                this.statementIds.addAll(statementIds);
            }
            return this;
        }

        public Builder addStatementId(String statementId) {
            if (statementId != null) {
                this.statementIds.add(statementId);
            }
            return this;
        }

        public Builder sourceIds(Set<String> sourceIds) {
            if (sourceIds != null) {
                this.sourceIds.addAll(sourceIds);
            }
            return this;
        }

        public Builder addSourceId(String sourceId) {
            if (sourceId != null) {
                this.sourceIds.add(sourceId);
            }
            return this;
        }

        public Builder currency(String currency) {
            this.currency = currency;
            return this;
        }

        public ReceiptQueryContext build() {
            return new ReceiptQueryContext(this);
        }
    }
}
