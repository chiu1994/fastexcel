package cn.idev.excel.test.core.receipt;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

import cn.idev.excel.test.receipt.ReceiptBusinessType;
import cn.idev.excel.test.receipt.ReceiptQueryContext;
import cn.idev.excel.test.receipt.ReceiptSourceRecord;
import cn.idev.excel.test.receipt.config.ReceiptTableProperties;
import cn.idev.excel.test.receipt.config.ReceiptTableProperties.ColumnMapping;
import cn.idev.excel.test.receipt.config.ReceiptTableProperties.TableDefinition;
import cn.idev.excel.test.receipt.provider.AgreementCollectionProvider;
import cn.idev.excel.test.receipt.provider.PaymentCollectionProvider;
import cn.idev.excel.test.receipt.provider.PayoutReceiptProvider;
import cn.idev.excel.test.receipt.provider.QuickCollectionProvider;
import cn.idev.excel.test.receipt.provider.ReceiptDataProvider;
import cn.idev.excel.test.receipt.provider.ReceiptDataProviderException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Validates the SQL + mapping logic for each business-specific provider.
 */
class ReceiptDataProvidersTest {

    @ParameterizedTest
    @EnumSource(ReceiptBusinessType.class)
    void fetchBuildsQueriesPerBusinessType(ReceiptBusinessType businessType) {
        NamedParameterJdbcTemplate jdbcTemplate = mock(NamedParameterJdbcTemplate.class);
        ReceiptTableProperties properties = tableProperties();
        ReceiptDataProvider provider = createProvider(businessType, jdbcTemplate, properties);

        AtomicReference<String> sqlCapture = new AtomicReference<>();
        AtomicReference<MapSqlParameterSource> paramsCapture = new AtomicReference<>();

        when(jdbcTemplate.query(anyString(), any(MapSqlParameterSource.class), any(RowMapper.class))).thenAnswer(inv -> {
            sqlCapture.set(inv.getArgument(0));
            MapSqlParameterSource params = inv.getArgument(1);
            paramsCapture.set(params);
            @SuppressWarnings("unchecked")
            RowMapper<ReceiptSourceRecord> mapper = inv.getArgument(2);
            ResultSet resultSet = mockResultSet(businessType);
            ReceiptSourceRecord record = mapper.mapRow(resultSet, 0);
            return Collections.singletonList(record);
        });

        ReceiptQueryContext context = ReceiptQueryContext.builder()
            .businessType(businessType)
            .merchantId("merchant-1")
            .startDate(LocalDate.of(2024, 1, 1))
            .endDate(LocalDate.of(2024, 1, 31))
            .currency("CNY")
            .orderIds(new LinkedHashSet<>(Arrays.asList("order-1", "order-2")))
            .statementIds(new LinkedHashSet<>(Collections.singletonList("statement-1")))
            .sourceIds(new LinkedHashSet<>(Collections.singletonList("source-1")))
            .build();

        List<ReceiptSourceRecord> records = provider.fetch(context);

        Assertions.assertEquals(1, records.size());
        ReceiptSourceRecord record = records.get(0);
        Assertions.assertEquals(businessType, record.getBusinessType());
        Assertions.assertEquals(businessType.name() + "-source", record.getSourceId());
        Assertions.assertEquals("merchant-1", record.getMerchantId());
        Assertions.assertEquals("Demo Merchant", record.getMerchantName());
        Assertions.assertEquals("order-source", record.getOrderId());
        Assertions.assertEquals("statement-source", record.getStatementId());
        Assertions.assertEquals(new BigDecimal("12.34"), record.getAmount());
        Assertions.assertEquals("CNY", record.getCurrency());
        Assertions.assertEquals(LocalDateTime.of(2024, 2, 2, 1, 0), record.getCompletedAt());

        String sql = sqlCapture.get();
        Assertions.assertNotNull(sql, "SQL should be captured");
        Assertions.assertTrue(sql.contains(properties.requireTable(businessType).getName()));
        Assertions.assertTrue(sql.contains("IN (:orderIds)"));
        Assertions.assertTrue(sql.contains("IN (:statementIds)"));
        Assertions.assertTrue(sql.contains("IN (:sourceIds)"));

        MapSqlParameterSource params = paramsCapture.get();
        Assertions.assertNotNull(params, "Parameter source should be captured");
        Assertions.assertEquals("merchant-1", params.getValue("merchantId"));
        Assertions.assertEquals(LocalDate.of(2024, 1, 1).atStartOfDay(), params.getValue("startDate"));
        Assertions.assertEquals(LocalDate.of(2024, 1, 31).atTime(23, 59, 59, 999_999_999),
            params.getValue("endDate"));
        Assertions.assertEquals(context.getOrderIds(), params.getValue("orderIds"));
        Assertions.assertEquals(context.getStatementIds(), params.getValue("statementIds"));
        Assertions.assertEquals(context.getSourceIds(), params.getValue("sourceIds"));
        Assertions.assertEquals("CNY", params.getValue("currency"));
    }

    @Test
    void fetchThrowsWhenEmpty() {
        NamedParameterJdbcTemplate jdbcTemplate = mock(NamedParameterJdbcTemplate.class);
        when(jdbcTemplate.query(anyString(), any(MapSqlParameterSource.class), any(RowMapper.class)))
            .thenReturn(Collections.emptyList());
        ReceiptDataProvider provider = createProvider(ReceiptBusinessType.PAYOUT, jdbcTemplate, tableProperties());
        ReceiptQueryContext context = ReceiptQueryContext.builder()
            .businessType(ReceiptBusinessType.PAYOUT)
            .merchantId("merchant-1")
            .build();

        Assertions.assertThrows(ReceiptDataProviderException.class, () -> provider.fetch(context));
    }

    private ReceiptDataProvider createProvider(ReceiptBusinessType type, NamedParameterJdbcTemplate jdbcTemplate,
            ReceiptTableProperties properties) {
        switch (type) {
            case PAYOUT:
                return new PayoutReceiptProvider(jdbcTemplate, properties);
            case COLLECTION_AGREEMENT:
                return new AgreementCollectionProvider(jdbcTemplate, properties);
            case COLLECTION_PAYMENT:
                return new PaymentCollectionProvider(jdbcTemplate, properties);
            case COLLECTION_QUICK:
                return new QuickCollectionProvider(jdbcTemplate, properties);
            default:
                throw new IllegalArgumentException("Unsupported type " + type);
        }
    }

    private ReceiptTableProperties tableProperties() {
        ReceiptTableProperties properties = new ReceiptTableProperties();
        Map<ReceiptBusinessType, TableDefinition> tables = new EnumMap<>(ReceiptBusinessType.class);
        tables.put(ReceiptBusinessType.PAYOUT, table("payout_table", "payout"));
        tables.put(ReceiptBusinessType.COLLECTION_AGREEMENT, table("collection_agreement_table", "agreement"));
        tables.put(ReceiptBusinessType.COLLECTION_PAYMENT, table("collection_payment_table", "payment"));
        tables.put(ReceiptBusinessType.COLLECTION_QUICK, table("collection_quick_table", "quick"));
        properties.setTables(tables);
        return properties;
    }

    private TableDefinition table(String tableName, String prefix) {
        TableDefinition table = new TableDefinition();
        table.setName(tableName);
        ColumnMapping columns = new ColumnMapping();
        columns.setSourceId(prefix + "_id");
        columns.setMerchantId(prefix + "_merchant_id");
        columns.setMerchantName(prefix + "_merchant_name");
        columns.setOrderId(prefix + "_order_id");
        columns.setStatementId(prefix + "_statement_id");
        columns.setAmount(prefix + "_amount");
        columns.setCurrency(prefix + "_currency");
        columns.setCompletedAt(prefix + "_completed_at");
        table.setColumns(columns);
        return table;
    }

    private ResultSet mockResultSet(ReceiptBusinessType businessType) {
        ResultSet resultSet = mock(ResultSet.class);
        when(resultSet.getString("receipt_id")).thenReturn(businessType.name() + "-source");
        when(resultSet.getString("merchant_id")).thenReturn("merchant-1");
        when(resultSet.getString("merchant_name")).thenReturn("Demo Merchant");
        when(resultSet.getString("order_id")).thenReturn("order-source");
        when(resultSet.getString("statement_id")).thenReturn("statement-source");
        when(resultSet.getBigDecimal("amount_value")).thenReturn(new BigDecimal("12.34"));
        when(resultSet.getString("currency_code")).thenReturn("CNY");
        when(resultSet.getTimestamp("completed_at_value"))
            .thenReturn(Timestamp.valueOf(LocalDateTime.of(2024, 2, 2, 1, 0)));
        return resultSet;
    }
}
