package cn.idev.excel.test.receipt.provider;

import cn.idev.excel.test.receipt.ReceiptBusinessType;
import cn.idev.excel.test.receipt.config.ReceiptTableProperties;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

/**
 * Fetches quick collection receipts.
 */
public class QuickCollectionProvider extends AbstractJdbcReceiptDataProvider {

    public QuickCollectionProvider(NamedParameterJdbcTemplate jdbcTemplate, ReceiptTableProperties tableProperties) {
        super(jdbcTemplate, tableProperties);
    }

    @Override
    public ReceiptBusinessType getBusinessType() {
        return ReceiptBusinessType.COLLECTION_QUICK;
    }
}
