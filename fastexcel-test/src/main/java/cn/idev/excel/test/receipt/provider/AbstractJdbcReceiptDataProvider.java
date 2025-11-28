package cn.idev.excel.test.receipt.provider;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Objects;

import cn.idev.excel.test.receipt.ReceiptBusinessType;
import cn.idev.excel.test.receipt.ReceiptQueryContext;
import cn.idev.excel.test.receipt.ReceiptSourceRecord;
import cn.idev.excel.test.receipt.config.ReceiptTableProperties;
import cn.idev.excel.test.receipt.config.ReceiptTableProperties.ColumnMapping;
import cn.idev.excel.test.receipt.config.ReceiptTableProperties.TableDefinition;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

/**
 * Base JDBC-backed provider that converts rows into {@link ReceiptSourceRecord} values.
 */
public abstract class AbstractJdbcReceiptDataProvider implements ReceiptDataProvider {

    private static final String ALIAS_SOURCE_ID = "receipt_id";
    private static final String ALIAS_MERCHANT_ID = "merchant_id";
    private static final String ALIAS_MERCHANT_NAME = "merchant_name";
    private static final String ALIAS_ORDER_ID = "order_id";
    private static final String ALIAS_STATEMENT_ID = "statement_id";
    private static final String ALIAS_AMOUNT = "amount_value";
    private static final String ALIAS_CURRENCY = "currency_code";
    private static final String ALIAS_COMPLETED_AT = "completed_at_value";

    private final NamedParameterJdbcTemplate jdbcTemplate;
    private final ReceiptTableProperties tableProperties;

    protected AbstractJdbcReceiptDataProvider(NamedParameterJdbcTemplate jdbcTemplate,
            ReceiptTableProperties tableProperties) {
        this.jdbcTemplate = Objects.requireNonNull(jdbcTemplate, "jdbcTemplate must not be null");
        this.tableProperties = Objects.requireNonNull(tableProperties, "tableProperties must not be null");
    }

    @Override
    public final List<ReceiptSourceRecord> fetch(ReceiptQueryContext context) {
        Objects.requireNonNull(context, "context must not be null");
        TableDefinition tableDefinition = tableProperties.requireTable(getBusinessType());
        String sql = buildSql(tableDefinition, context);
        MapSqlParameterSource parameters = buildParameters(context);
        try {
            List<ReceiptSourceRecord> records = jdbcTemplate.query(sql, parameters, rowMapper());
            return requireData(records, context);
        } catch (DataAccessException ex) {
            throw new ReceiptDataProviderException("Failed to query receipts for " + getBusinessType(), ex);
        }
    }

    private String buildSql(TableDefinition tableDefinition, ReceiptQueryContext context) {
        ColumnMapping columns = tableDefinition.getColumns();
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT ")
            .append(columns.getSourceId()).append(" AS ").append(ALIAS_SOURCE_ID).append(',')
            .append(' ').append(columns.getMerchantId()).append(" AS ").append(ALIAS_MERCHANT_ID).append(',')
            .append(' ').append(columns.getMerchantName()).append(" AS ").append(ALIAS_MERCHANT_NAME).append(',')
            .append(' ').append(columns.getOrderId()).append(" AS ").append(ALIAS_ORDER_ID).append(',')
            .append(' ').append(columns.getStatementId()).append(" AS ").append(ALIAS_STATEMENT_ID).append(',')
            .append(' ').append(columns.getAmount()).append(" AS ").append(ALIAS_AMOUNT).append(',')
            .append(' ').append(columns.getCurrency()).append(" AS ").append(ALIAS_CURRENCY).append(',')
            .append(' ').append(columns.getCompletedAt()).append(" AS ").append(ALIAS_COMPLETED_AT)
            .append(" FROM ").append(tableDefinition.getName())
            .append(" WHERE 1=1");

        appendCommonFilters(sql, context, columns);
        customizeFilters(sql, context, columns);
        sql.append(' ').append("ORDER BY ").append(columns.getCompletedAt()).append(" ASC");
        return sql.toString();
    }

    private void appendCommonFilters(StringBuilder sql, ReceiptQueryContext context, ColumnMapping columns) {
        if (context.getMerchantId() != null) {
            sql.append(" AND ").append(columns.getMerchantId()).append(" = :merchantId");
        }
        if (context.getStartDate() != null) {
            sql.append(" AND ").append(columns.getCompletedAt()).append(" >= :startDate");
        }
        if (context.getEndDate() != null) {
            sql.append(" AND ").append(columns.getCompletedAt()).append(" <= :endDate");
        }
        if (context.hasOrderIds()) {
            sql.append(" AND ").append(columns.getOrderId()).append(" IN (:orderIds)");
        }
        if (context.hasStatementIds()) {
            sql.append(" AND ").append(columns.getStatementId()).append(" IN (:statementIds)");
        }
        if (context.hasSourceIds()) {
            sql.append(" AND ").append(columns.getSourceId()).append(" IN (:sourceIds)");
        }
        if (context.getCurrency() != null) {
            sql.append(" AND ").append(columns.getCurrency()).append(" = :currency");
        }
    }

    protected void customizeFilters(StringBuilder sql, ReceiptQueryContext context, ColumnMapping columns) {
        // hook for subclasses
    }

    private MapSqlParameterSource buildParameters(ReceiptQueryContext context) {
        MapSqlParameterSource params = new MapSqlParameterSource();
        if (context.getMerchantId() != null) {
            params.addValue("merchantId", context.getMerchantId());
        }
        LocalDateTime start = toStart(context.getStartDate());
        if (start != null) {
            params.addValue("startDate", start);
        }
        LocalDateTime end = toEnd(context.getEndDate());
        if (end != null) {
            params.addValue("endDate", end);
        }
        if (context.hasOrderIds()) {
            params.addValue("orderIds", context.getOrderIds());
        }
        if (context.hasStatementIds()) {
            params.addValue("statementIds", context.getStatementIds());
        }
        if (context.hasSourceIds()) {
            params.addValue("sourceIds", context.getSourceIds());
        }
        if (context.getCurrency() != null) {
            params.addValue("currency", context.getCurrency());
        }
        customizeParameters(context, params);
        return params;
    }

    protected void customizeParameters(ReceiptQueryContext context, MapSqlParameterSource parameters) {
        // hook for subclasses
    }

    private RowMapper<ReceiptSourceRecord> rowMapper() {
        return new ReceiptRowMapper(getBusinessType());
    }

    private LocalDateTime toStart(LocalDate date) {
        return date == null ? null : date.atStartOfDay();
    }

    private LocalDateTime toEnd(LocalDate date) {
        return date == null ? null : date.atTime(LocalTime.MAX);
    }

    private static final class ReceiptRowMapper implements RowMapper<ReceiptSourceRecord> {
        private final ReceiptBusinessType businessType;

        private ReceiptRowMapper(ReceiptBusinessType businessType) {
            this.businessType = businessType;
        }

        @Override
        public ReceiptSourceRecord mapRow(ResultSet rs, int rowNum) throws SQLException {
            String sourceId = rs.getString(ALIAS_SOURCE_ID);
            String merchantId = rs.getString(ALIAS_MERCHANT_ID);
            String merchantName = rs.getString(ALIAS_MERCHANT_NAME);
            String orderId = rs.getString(ALIAS_ORDER_ID);
            String statementId = rs.getString(ALIAS_STATEMENT_ID);
            BigDecimal amount = rs.getBigDecimal(ALIAS_AMOUNT);
            String currency = rs.getString(ALIAS_CURRENCY);
            Timestamp timestamp = rs.getTimestamp(ALIAS_COMPLETED_AT);
            LocalDateTime completedAt = timestamp == null ? null : timestamp.toLocalDateTime();
            return ReceiptSourceRecord.builder()
                .businessType(businessType)
                .sourceId(sourceId)
                .merchantId(merchantId)
                .merchantName(merchantName)
                .orderId(orderId)
                .statementId(statementId)
                .amount(amount)
                .currency(currency)
                .completedAt(completedAt)
                .build();
        }
    }
}
