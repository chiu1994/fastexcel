package cn.idev.excel.test.receipt.provider;

import cn.idev.excel.test.receipt.ReceiptBusinessType;
import cn.idev.excel.test.receipt.config.ReceiptTableProperties;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

/**
 * Fetches collection agreement receipts.
 */
public class AgreementCollectionProvider extends AbstractJdbcReceiptDataProvider {

    public AgreementCollectionProvider(NamedParameterJdbcTemplate jdbcTemplate,
            ReceiptTableProperties tableProperties) {
        super(jdbcTemplate, tableProperties);
    }

    @Override
    public ReceiptBusinessType getBusinessType() {
        return ReceiptBusinessType.COLLECTION_AGREEMENT;
    }
}
