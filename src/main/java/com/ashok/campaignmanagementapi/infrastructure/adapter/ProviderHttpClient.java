package com.ashok.campaignmanagementapi.infrastructure.adapter;

import com.ashok.campaignmanagementapi.application.port.DeliveryProviderException;
import com.ashok.campaignmanagementapi.application.port.DeliveryReceipt;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.core.IntervalFunction;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryConfig;
import io.micrometer.core.instrument.MeterRegistry;
import java.net.http.HttpClient;
import java.time.Duration;
import java.util.function.Supplier;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

/**
 * HTTP client shared by the provider adapters, with timeouts, retry and a circuit breaker.
 *
 * <p>The retry covers short glitches. When the circuit is open the call fails at once, and the
 * outbox tries again later.
 */
public class ProviderHttpClient {

    private static final String PATH = "/messages";
    private static final String IDEMPOTENCY_HEADER = "Idempotency-Key";

    private final RestClient client;
    private final Retry retry;
    private final CircuitBreaker circuitBreaker;
    private final MeterRegistry metrics;
    private final String provider;

    public ProviderHttpClient(RestClient.Builder builder, ProviderSettings settings,
                              CircuitBreakerRegistry circuitBreakers, MeterRegistry metrics) {
        JdkClientHttpRequestFactory requests = new JdkClientHttpRequestFactory(
                HttpClient.newBuilder().connectTimeout(settings.connectTimeout()).build());
        requests.setReadTimeout(settings.readTimeout());
        this.client = builder.clone().baseUrl(settings.baseUrl()).requestFactory(requests).build();
        this.retry = Retry.of(settings.name(), RetryConfig.custom()
                .maxAttempts(settings.attempts())
                .intervalFunction(IntervalFunction.ofExponentialRandomBackoff(
                        Duration.ofMillis(200), 2.0, 0.5, ProviderSettings.MAX_PAUSE))
                .retryOnException(ProviderHttpClient::isTransient)
                .build());
        this.circuitBreaker = circuitBreakers.circuitBreaker(settings.name());
        this.metrics = metrics;
        this.provider = settings.name();
    }

    /**
     * Limits for every provider: open after half of the last 20 calls failed, and test again after
     * 30 seconds. Rejected messages do not count, because the provider itself is healthy then.
     *
     * @return circuit breaker configuration
     */
    public static CircuitBreakerConfig circuitBreakerConfig() {
        return CircuitBreakerConfig.custom()
                .slidingWindowSize(20)
                .minimumNumberOfCalls(10)
                .failureRateThreshold(50)
                .waitDurationInOpenState(Duration.ofSeconds(30))
                .permittedNumberOfCallsInHalfOpenState(3)
                .recordException(ProviderHttpClient::isTransient)
                .build();
    }

    public DeliveryReceipt send(String idempotencyKey, Object message) {
        Supplier<DeliveryReceipt> call = () -> post(idempotencyKey, message);
        try {
            return Retry.decorateSupplier(retry, CircuitBreaker.decorateSupplier(circuitBreaker, call)).get();
        } catch (CallNotPermittedException open) {
            countFailure("circuit_open");
            throw new DeliveryProviderException("The " + provider + " provider is paused after repeated failures",
                    true, open);
        } catch (DeliveryProviderException failure) {
            countFailure(failure.isRetryable() ? "unavailable" : "rejected");
            throw failure;
        }
    }

    /** Drops the cause of error responses on purpose, because it holds the provider's response body. */
    @SuppressWarnings("PMD.PreserveStackTrace")
    private DeliveryReceipt post(String idempotencyKey, Object message) {
        try {
            ProviderResponse response = client.post()
                    .uri(PATH)
                    .contentType(MediaType.APPLICATION_JSON)
                    .accept(MediaType.APPLICATION_JSON)
                    .header(IDEMPOTENCY_HEADER, idempotencyKey)
                    .body(message)
                    .retrieve()
                    .body(ProviderResponse.class);
            return new DeliveryReceipt(
                    response == null || response.reference() == null ? idempotencyKey : response.reference());
        } catch (RestClientResponseException error) {
            HttpStatusCode status = error.getStatusCode();
            throw new DeliveryProviderException("The " + provider + " provider answered with status " + status.value(),
                    isTransient(status), null);
        } catch (RestClientException error) {
            throw new DeliveryProviderException("The " + provider + " provider could not be reached", true, error);
        }
    }

    private static boolean isTransient(HttpStatusCode status) {
        return status.is5xxServerError() || status.value() == 408 || status.value() == 429;
    }

    private static boolean isTransient(Throwable failure) {
        return failure instanceof DeliveryProviderException problem && problem.isRetryable();
    }

    private void countFailure(String reason) {
        metrics.counter("campaign.provider.failures", "provider", provider, "reason", reason).increment();
    }

    /**
     * Response of a provider.
     *
     * @param reference reference of the accepted message
     */
    private record ProviderResponse(String reference) {
    }
}
