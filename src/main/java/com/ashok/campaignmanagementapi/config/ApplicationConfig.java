package com.ashok.campaignmanagementapi.config;


import java.time.Clock;

import com.ashok.campaignmanagementapi.application.service.DeliverySettings;
import com.ashok.campaignmanagementapi.application.service.IdempotencySettings;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Beans the application layer needs but must not create from configuration itself. */
@Configuration(proxyBeanMethods = false)
public class ApplicationConfig {

    @Bean
    Clock clock() {
        return Clock.systemUTC();
    }

    @Bean
    DeliverySettings deliverySettings(CampaignProperties properties) {
        CampaignProperties.Outbox outbox = properties.outbox();
        return new DeliverySettings(outbox.maxAttempts(), outbox.firstDelay(), outbox.maxDelay());
    }

    @Bean
    IdempotencySettings idempotencySettings(CampaignProperties properties) {
        return new IdempotencySettings(
                properties.idempotency().retention(), properties.idempotency().unfinishedTimeout());
    }
}
