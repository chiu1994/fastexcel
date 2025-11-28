package cn.idev.excel.test.receipt.config;

import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

import cn.idev.excel.test.receipt.ReceiptBusinessType;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Column mapping and table metadata for each receipt business type.
 */
@ConfigurationProperties(prefix = "receipt")
public class ReceiptTableProperties {

    private Map<ReceiptBusinessType, TableDefinition> tables = new EnumMap<>(ReceiptBusinessType.class);

    public Map<ReceiptBusinessType, TableDefinition> getTables() {
        return tables;
    }

    public void setTables(Map<ReceiptBusinessType, TableDefinition> tables) {
        if (tables == null) {
            this.tables = new EnumMap<>(ReceiptBusinessType.class);
        } else {
            this.tables = new EnumMap<>(tables);
        }
    }

    public TableDefinition requireTable(ReceiptBusinessType businessType) {
        TableDefinition tableDefinition = tables.get(businessType);
        if (tableDefinition == null) {
            throw new IllegalStateException("No table definition configured for " + businessType);
        }
        tableDefinition.validate();
        return tableDefinition;
    }

    public static final class TableDefinition {
        private String name;
        private ColumnMapping columns = new ColumnMapping();

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public ColumnMapping getColumns() {
            return columns;
        }

        public void setColumns(ColumnMapping columns) {
            this.columns = columns;
        }

        void validate() {
            if (name == null || name.isEmpty()) {
                throw new IllegalStateException("Table name must be provided for receipt provider");
            }
            Objects.requireNonNull(columns, "Column mappings must be provided");
            columns.validate();
        }
    }

    public static final class ColumnMapping {
        private String sourceId;
        private String merchantId;
        private String merchantName;
        private String orderId;
        private String statementId;
        private String amount;
        private String currency;
        private String completedAt;

        public String getSourceId() {
            return sourceId;
        }

        public void setSourceId(String sourceId) {
            this.sourceId = sourceId;
        }

        public String getMerchantId() {
            return merchantId;
        }

        public void setMerchantId(String merchantId) {
            this.merchantId = merchantId;
        }

        public String getMerchantName() {
            return merchantName;
        }

        public void setMerchantName(String merchantName) {
            this.merchantName = merchantName;
        }

        public String getOrderId() {
            return orderId;
        }

        public void setOrderId(String orderId) {
            this.orderId = orderId;
        }

        public String getStatementId() {
            return statementId;
        }

        public void setStatementId(String statementId) {
            this.statementId = statementId;
        }

        public String getAmount() {
            return amount;
        }

        public void setAmount(String amount) {
            this.amount = amount;
        }

        public String getCurrency() {
            return currency;
        }

        public void setCurrency(String currency) {
            this.currency = currency;
        }

        public String getCompletedAt() {
            return completedAt;
        }

        public void setCompletedAt(String completedAt) {
            this.completedAt = completedAt;
        }

        void validate() {
            require("sourceId", sourceId);
            require("merchantId", merchantId);
            require("merchantName", merchantName);
            require("orderId", orderId);
            require("statementId", statementId);
            require("amount", amount);
            require("currency", currency);
            require("completedAt", completedAt);
        }

        private void require(String field, String value) {
            if (value == null || value.isEmpty()) {
                throw new IllegalStateException("Column '" + field + "' must be configured for receipt tables");
            }
        }
    }
}
