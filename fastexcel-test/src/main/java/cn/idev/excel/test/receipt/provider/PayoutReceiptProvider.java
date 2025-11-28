package cn.idev.excel.test.receipt.provider;

import cn.idev.excel.test.receipt.ReceiptBusinessType;
import cn.idev.excel.test.receipt.config.ReceiptTableProperties;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

/**
 * Fetches payout receipt rows.
 */
public class PayoutReceiptProvider extends AbstractJdbcReceiptDataProvider {

    public PayoutReceiptProvider(NamedParameterJdbcTemplate jdbcTemplate, ReceiptTableProperties tableProperties) {
        super(jdbcTemplate, tableProperties);
    }

    @Override
    public ReceiptBusinessType getBusinessType() {
        return ReceiptBusinessType.PAYOUT;
    }
}
