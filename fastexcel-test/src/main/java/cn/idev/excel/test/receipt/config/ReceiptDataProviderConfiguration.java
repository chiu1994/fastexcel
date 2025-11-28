package cn.idev.excel.test.receipt.config;

import java.util.List;

import cn.idev.excel.test.receipt.provider.AgreementCollectionProvider;
import cn.idev.excel.test.receipt.provider.PaymentCollectionProvider;
import cn.idev.excel.test.receipt.provider.PayoutReceiptProvider;
import cn.idev.excel.test.receipt.provider.QuickCollectionProvider;
import cn.idev.excel.test.receipt.provider.ReceiptDataProvider;
import cn.idev.excel.test.receipt.provider.ReceiptDataProviderRegistry;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

/**
 * Wires the concrete provider beans plus their registry for applications that import this module.
 */
@Configuration
@EnableConfigurationProperties(ReceiptTableProperties.class)
public class ReceiptDataProviderConfiguration {

    @Bean
    public PayoutReceiptProvider payoutReceiptProvider(NamedParameterJdbcTemplate jdbcTemplate,
            ReceiptTableProperties tableProperties) {
        return new PayoutReceiptProvider(jdbcTemplate, tableProperties);
    }

    @Bean
    public AgreementCollectionProvider agreementCollectionProvider(NamedParameterJdbcTemplate jdbcTemplate,
            ReceiptTableProperties tableProperties) {
        return new AgreementCollectionProvider(jdbcTemplate, tableProperties);
    }

    @Bean
    public PaymentCollectionProvider paymentCollectionProvider(NamedParameterJdbcTemplate jdbcTemplate,
            ReceiptTableProperties tableProperties) {
        return new PaymentCollectionProvider(jdbcTemplate, tableProperties);
    }

    @Bean
    public QuickCollectionProvider quickCollectionProvider(NamedParameterJdbcTemplate jdbcTemplate,
            ReceiptTableProperties tableProperties) {
        return new QuickCollectionProvider(jdbcTemplate, tableProperties);
    }

    @Bean
    public ReceiptDataProviderRegistry receiptDataProviderRegistry(List<ReceiptDataProvider> providers) {
        return new ReceiptDataProviderRegistry(providers);
    }
}
