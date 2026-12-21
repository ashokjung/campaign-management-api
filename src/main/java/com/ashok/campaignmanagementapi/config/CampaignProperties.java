package com.ashok.campaignmanagementapi.config;

import com.ashok.campaignmanagementapi.infrastructure.adapter.ProviderSettings;
import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.net.URI;
import java.time.Duration;
import java.util.List;
import java.util.stream.Stream;
import org.hibernate.validator.constraints.time.DurationMin;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * All settings the service defines for itself, under the {@code campaign} prefix.
 *
 * <p>Spring validates them while it starts, so a missing or contradictory value stops the
 * application before it accepts traffic.
 *
 * @param outbox background delivery of publishing work
 * @param idempotency stored responses for repeated requests
 * @param rateLimit request limit for each client
 * @param cors browser origins that may call the API
 * @param providers external delivery providers
 * @param security how roles are read from tokens
 * @param workers background workers
 */
@Validated
@ConfigurationProperties("campaign")
public record CampaignProperties(
        @NotNull @Valid Outbox outbox,
        @NotNull @Valid Idempotency idempotency,
        @NotNull @Valid RateLimit rateLimit,
        @NotNull @Valid Cors cors,
        @NotNull @Valid Providers providers,
        @NotNull @Valid Security security,
        @NotNull @Valid Workers workers) {

    /** Longest pause between two immediate attempts at a provider. */
    private static final Duration MAX_PAUSE = ProviderSettings.MAX_PAUSE;

    /**
     * A lease that ends during a delivery would let a second worker send the same event.
     *
     * @return whether the lease is longer than the slowest delivery, with all immediate attempts
     */
    @AssertTrue(message = "campaign.outbox.lease must exceed the timeouts of all immediate provider attempts")
    public boolean isLeaseLongerThanSlowestDelivery() {
        if (outbox == null || outbox.lease() == null || providers == null) {
            return true; // @NotNull reports these
        }
        return providers.all()
                .filter(Provider::hasTimeouts)
                .allMatch(provider -> outbox.lease().compareTo(slowestDelivery(provider)) > 0);
    }

    private Duration slowestDelivery(Provider provider) {
        int attempts = providers.attempts();
        return provider.longestCall().multipliedBy(attempts).plus(MAX_PAUSE.multipliedBy(attempts - 1L));
    }

    /**
     * Outbox worker settings.
     *
     * @param batchSize most events claimed at once
     * @param pollInterval pause between polls
     * @param lease how long a worker owns a claimed event
     * @param maxAttempts attempts before an event is marked failed
     * @param firstDelay wait after the first failed attempt, doubled each time
     * @param maxDelay longest wait between attempts
     */
    public record Outbox(
            @Min(1) @Max(500) int batchSize,
            @NotNull @DurationMin(millis = 100) Duration pollInterval,
            @NotNull @DurationMin(seconds = 1) Duration lease,
            @Min(1) @Max(20) int maxAttempts,
            @NotNull @DurationMin(seconds = 1) Duration firstDelay,
            @NotNull @DurationMin(seconds = 1) Duration maxDelay) {
    }

    /**
     * Idempotency settings.
     *
     * @param retention how long a stored response can be replayed
     * @param unfinishedTimeout when an unfinished request no longer blocks its key
     */
    public record Idempotency(
            @NotNull @DurationMin(minutes = 1) Duration retention,
            @NotNull @DurationMin(seconds = 10) Duration unfinishedTimeout) {
    }

    /**
     * Token bucket settings. The limit applies to each client on each replica.
     *
     * @param capacity requests allowed in one period
     * @param period time in which the bucket refills completely
     */
    public record RateLimit(
            @Min(1) int capacity,
            @NotNull @DurationMin(seconds = 1) Duration period) {
    }

    /**
     * Cross-origin settings.
     *
     * @param allowedOrigins exact origins; an empty list allows none
     */
    public record Cors(List<String> allowedOrigins) {

        public Cors {
            allowedOrigins = allowedOrigins == null ? List.of() : List.copyOf(allowedOrigins);
        }

        /**
         * Rejects wildcards, which would let any website call the API from a browser.
         *
         * @return whether every origin is exact
         */
        @AssertTrue(message = "campaign.cors.allowed-origins must list exact origins, without wildcards")
        public boolean isWithoutWildcards() {
            return allowedOrigins.stream().noneMatch(origin -> origin.contains("*"));
        }
    }

    /**
     * The external delivery providers.
     *
     * @param mode http for real providers, simulated for local development
     * @param attempts immediate attempts for each delivery
     * @param requireHttps whether plain HTTP provider URLs are rejected
     * @param email email provider
     * @param sms SMS provider
     * @param push push notification provider
     */
    public record Providers(
            @NotNull Mode mode,
            @Min(1) @Max(5) int attempts,
            boolean requireHttps,
            @NotNull @Valid Provider email,
            @NotNull @Valid Provider sms,
            @NotNull @Valid Provider push) {

        /** Where deliveries go. */
        public enum Mode {
            HTTP,
            SIMULATED
        }

        /**
         * Checks provider URLs against {@code requireHttps}.
         *
         * @return whether every provider URL uses an allowed scheme
         */
        @AssertTrue(message = "campaign.providers base URLs must use https when require-https is true")
        public boolean isTransportAllowed() {
            return !requireHttps
                    || all().map(Provider::baseUrl)
                    .allMatch(url -> url == null || "https".equalsIgnoreCase(url.getScheme()));
        }

        Stream<Provider> all() {
            return Stream.of(email, sms, push).filter(provider -> provider != null);
        }
    }

    /**
     * One provider endpoint.
     *
     * @param baseUrl root address of the provider API
     * @param connectTimeout longest wait for a connection
     * @param readTimeout longest wait for a response
     */
    public record Provider(
            @NotNull URI baseUrl,
            @NotNull @DurationMin(millis = 1) Duration connectTimeout,
            @NotNull @DurationMin(millis = 1) Duration readTimeout) {

        /**
         * Requires a full URL, so that a blank environment variable is caught at startup.
         *
         * @return whether the URL is absolute and names a host
         */
        @AssertTrue(message = "base-url must be an absolute http or https URL")
        public boolean isBaseUrlAbsolute() {
            return baseUrl == null || baseUrl.getHost() != null
                    && ("http".equalsIgnoreCase(baseUrl.getScheme())
                    || "https".equalsIgnoreCase(baseUrl.getScheme()));
        }

        boolean hasTimeouts() {
            return connectTimeout != null && readTimeout != null;
        }

        Duration longestCall() {
            return connectTimeout.plus(readTimeout);
        }
    }

    /**
     * Token settings.
     *
     * @param rolesClaim claim that holds the roles, as a path with dots
     */
    public record Security(@NotBlank String rolesClaim) {
    }

    /**
     * Background worker settings.
     *
     * @param enabled whether this replica publishes and delivers campaigns
     */
    public record Workers(boolean enabled) {
    }
}
