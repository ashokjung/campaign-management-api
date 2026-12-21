package com.ashok.campaignmanagementapi.infrastructure.adapter;


import java.net.URI;
import java.time.Duration;

/**
 * Connection settings of one provider.
 *
 * @param name name used in metrics and logs
 * @param baseUrl root address of the provider API
 * @param connectTimeout longest wait for a connection
 * @param readTimeout longest wait for a response
 * @param attempts immediate attempts before the outbox takes over
 */
public record ProviderSettings(
        String name, URI baseUrl, Duration connectTimeout, Duration readTimeout, int attempts) {

    /** Longest pause between two immediate attempts. */
    public static final Duration MAX_PAUSE = Duration.ofSeconds(2);
}
