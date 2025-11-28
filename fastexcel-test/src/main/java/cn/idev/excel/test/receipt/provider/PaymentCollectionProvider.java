package cn.idev.excel.test.receipt.provider;

import cn.idev.excel.test.receipt.ReceiptBusinessType;
import cn.idev.excel.test.receipt.config.ReceiptTableProperties;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

/**
 * Fetches collection payment receipts.
 */
public class PaymentCollectionProvider extends AbstractJdbcReceiptDataProvider {

    public PaymentCollectionProvider(NamedParameterJdbcTemplate jdbcTemplate,
            ReceiptTableProperties tableProperties) {
        super(jdbcTemplate, tableProperties);
    }

    @Override
    public ReceiptBusinessType getBusinessType() {
        return ReceiptBusinessType.COLLECTION_PAYMENT;
    }
}
