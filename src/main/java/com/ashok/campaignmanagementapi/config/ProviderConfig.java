package com.ashok.campaignmanagementapi.config;

import com.ashok.campaignmanagementapi.application.port.EmailProviderPort;
import com.ashok.campaignmanagementapi.application.port.PushNotificationProviderPort;
import com.ashok.campaignmanagementapi.application.port.SmsProviderPort;
import com.ashok.campaignmanagementapi.infrastructure.adapter.*;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.micrometer.tagged.TaggedCircuitBreakerMetrics;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

/** Chooses between real provider adapters and the simulator. */
@Configuration(proxyBeanMethods = false)
public class ProviderConfig {

    /** Adapters that call the configured provider URLs. */
    @Configuration(proxyBeanMethods = false)
    @ConditionalOnProperty(name = "campaign.providers.mode", havingValue = "http", matchIfMissing = true)
    static class HttpProviders {

        private final RestClient.Builder builder;
        private final MeterRegistry metrics;
        private final CampaignProperties.Providers providers;
        private final CircuitBreakerRegistry circuitBreakers =
                CircuitBreakerRegistry.of(ProviderHttpClient.circuitBreakerConfig());

        HttpProviders(RestClient.Builder builder, MeterRegistry metrics, CampaignProperties properties) {
            this.builder = builder;
            this.metrics = metrics;
            this.providers = properties.providers();
            TaggedCircuitBreakerMetrics.ofCircuitBreakerRegistry(circuitBreakers).bindTo(metrics);
        }

        @Bean
        EmailProviderPort emailProvider() {
            return new EmailProviderAdapter(client("email", providers.email()));
        }

        @Bean
        SmsProviderPort smsProvider() {
            return new SmsProviderAdapter(client("sms", providers.sms()));
        }

        @Bean
        PushNotificationProviderPort pushNotificationProvider() {
            return new PushNotificationProviderAdapter(client("push", providers.push()));
        }

        private ProviderHttpClient client(String name, CampaignProperties.Provider provider) {
            return new ProviderHttpClient(builder, new ProviderSettings(name, provider.baseUrl(),
                    provider.connectTimeout(), provider.readTimeout(), providers.attempts()), circuitBreakers, metrics);
        }
    }

    /** One simulator for all channels. */
    @Configuration(proxyBeanMethods = false)
    @ConditionalOnProperty(name = "campaign.providers.mode", havingValue = "simulated")
    static class SimulatedProviders {

        @Bean
        SimulatedProviderAdapter simulatedProvider() {
            return new SimulatedProviderAdapter();
        }
    }
}
