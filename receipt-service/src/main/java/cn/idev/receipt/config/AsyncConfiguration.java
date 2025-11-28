package cn.idev.receipt.config;

import java.time.Clock;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@Configuration
@EnableAsync
@EnableConfigurationProperties(ReceiptProperties.class)
public class AsyncConfiguration {

    @Bean(name = "receiptTaskExecutor")
    public ThreadPoolTaskExecutor receiptTaskExecutor(ReceiptProperties properties) {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        ReceiptProperties.Async async = properties.getAsync();
        executor.setCorePoolSize(async.getCorePoolSize());
        executor.setMaxPoolSize(async.getMaxPoolSize());
        executor.setQueueCapacity(async.getQueueCapacity());
        executor.setKeepAliveSeconds(async.getKeepAliveSeconds());
        executor.setThreadNamePrefix("receipt-worker-");
        executor.setAllowCoreThreadTimeOut(true);
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.initialize();
        return executor;
    }

    @Bean
    public Clock systemClock() {
        return Clock.systemUTC();
    }
}
