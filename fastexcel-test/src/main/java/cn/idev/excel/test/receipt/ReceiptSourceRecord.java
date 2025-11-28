package cn.idev.excel.test.receipt;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Canonical representation of the source data required to render a receipt PDF.
 */
public final class ReceiptSourceRecord {

    private final ReceiptBusinessType businessType;
    private final String sourceId;
    private final String merchantId;
    private final String merchantName;
    private final String orderId;
    private final String statementId;
    private final BigDecimal amount;
    private final String currency;
    private final LocalDateTime completedAt;

    private ReceiptSourceRecord(Builder builder) {
        this.businessType = Objects.requireNonNull(builder.businessType, "businessType must not be null");
        this.sourceId = builder.sourceId;
        this.merchantId = builder.merchantId;
        this.merchantName = builder.merchantName;
        this.orderId = builder.orderId;
        this.statementId = builder.statementId;
        this.amount = builder.amount;
        this.currency = builder.currency;
        this.completedAt = builder.completedAt;
    }

    public static Builder builder() {
        return new Builder();
    }

    public ReceiptBusinessType getBusinessType() {
        return businessType;
    }

    public String getSourceId() {
        return sourceId;
    }

    public String getMerchantId() {
        return merchantId;
    }

    public String getMerchantName() {
        return merchantName;
    }

    public String getOrderId() {
        return orderId;
    }

    public String getStatementId() {
        return statementId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getCurrency() {
        return currency;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ReceiptSourceRecord)) {
            return false;
        }
        ReceiptSourceRecord that = (ReceiptSourceRecord)o;
        return businessType == that.businessType && Objects.equals(sourceId, that.sourceId) && Objects.equals(
            merchantId, that.merchantId) && Objects.equals(merchantName, that.merchantName) && Objects.equals(orderId,
            that.orderId) && Objects.equals(statementId, that.statementId) && Objects.equals(amount, that.amount)
            && Objects.equals(currency, that.currency) && Objects.equals(completedAt, that.completedAt);
    }

    @Override
    public int hashCode() {
        return Objects.hash(businessType, sourceId, merchantId, merchantName, orderId, statementId, amount, currency,
            completedAt);
    }

    @Override
    public String toString() {
        return "ReceiptSourceRecord{" +
            "businessType=" + businessType +
            ", sourceId='" + sourceId + '\'' +
            ", merchantId='" + merchantId + '\'' +
            ", merchantName='" + merchantName + '\'' +
            ", orderId='" + orderId + '\'' +
            ", statementId='" + statementId + '\'' +
            ", amount=" + amount +
            ", currency='" + currency + '\'' +
            ", completedAt=" + completedAt +
            '}';
    }

    public static final class Builder {
        private ReceiptBusinessType businessType;
        private String sourceId;
        private String merchantId;
        private String merchantName;
        private String orderId;
        private String statementId;
        private BigDecimal amount;
        private String currency;
        private LocalDateTime completedAt;

        private Builder() {
        }

        public Builder businessType(ReceiptBusinessType businessType) {
            this.businessType = businessType;
            return this;
        }

        public Builder sourceId(String sourceId) {
            this.sourceId = sourceId;
            return this;
        }

        public Builder merchantId(String merchantId) {
            this.merchantId = merchantId;
            return this;
        }

        public Builder merchantName(String merchantName) {
            this.merchantName = merchantName;
            return this;
        }

        public Builder orderId(String orderId) {
            this.orderId = orderId;
            return this;
        }

        public Builder statementId(String statementId) {
            this.statementId = statementId;
            return this;
        }

        public Builder amount(BigDecimal amount) {
            this.amount = amount;
            return this;
        }

        public Builder currency(String currency) {
            this.currency = currency;
            return this;
        }

        public Builder completedAt(LocalDateTime completedAt) {
            this.completedAt = completedAt;
            return this;
        }

        public ReceiptSourceRecord build() {
            return new ReceiptSourceRecord(this);
        }
    }
}
