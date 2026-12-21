package com.ashok.campaignmanagementapi.application.service;

import java.time.Duration;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

import com.ashok.campaignmanagementapi.application.delivery.DeliveryRequest;
import com.ashok.campaignmanagementapi.application.factory.DeliveryStrategyRegistry;
import com.ashok.campaignmanagementapi.application.port.DeliveryProviderException;
import com.ashok.campaignmanagementapi.application.port.DeliveryReceipt;
import com.ashok.campaignmanagementapi.application.port.OutboxEvent;
import com.ashok.campaignmanagementapi.application.usecase.RecordDeliveryResultUseCase;
import com.ashok.campaignmanagementapi.domain.campaign.exception.ConcurrentCampaignUpdateException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Handles one claimed event: load, send, record. The provider is called between two transactions
 * and never inside one, so this class must not be transactional.
 */
@Service
public class DeliveryProcessor {

    private static final Logger LOG = LoggerFactory.getLogger(DeliveryProcessor.class);
    private static final int MAX_SAVE_ATTEMPTS = 5;

    private final DeliveryRequestLoader loader;
    private final DeliveryStrategyRegistry strategies;
    private final RecordDeliveryResultUseCase results;
    private final DeliverySettings settings;

    public DeliveryProcessor(DeliveryRequestLoader loader, DeliveryStrategyRegistry strategies,
                             RecordDeliveryResultUseCase results, DeliverySettings settings) {
        this.loader = loader;
        this.strategies = strategies;
        this.results = results;
        this.settings = settings;
    }

    public void process(OutboxEvent event) {
        Optional<DeliveryRequest> request = loader.load(event);
        if (request.isEmpty()) {
            results.discard(event);
            return;
        }
        if (event.attempts() > settings.maxAttempts()) {
            // Only reached when earlier attempts crashed before they could record a result.
            save(() -> results.failed(event));
            return;
        }
        DeliveryReceipt receipt;
        try {
            receipt = strategies.strategyFor(event.channelType()).deliver(request.get());
        } catch (DeliveryProviderException failure) {
            handleFailure(event, failure);
            return;
        }
        save(() -> results.accepted(event, receipt));
    }

    private void handleFailure(OutboxEvent event, DeliveryProviderException failure) {
        boolean tryAgain = failure.isRetryable() && event.attempts() < settings.maxAttempts();
        LOG.warn("Delivery of campaign {} on {} failed on attempt {}; {}", event.campaignId().value(),
                event.channelType(), event.attempts(), tryAgain ? "trying again later" : "giving up", failure);
        if (tryAgain) {
            results.retryLater(event, delayAfter(event.attempts()));
        } else {
            save(() -> results.failed(event));
        }
    }

    /** Two channels can finish at once. The slower one reads the campaign again and saves once more. */
    private static void save(Runnable update) {
        for (int attempt = 1; ; attempt++) {
            try {
                update.run();
                return;
            } catch (ConcurrentCampaignUpdateException conflict) {
                if (attempt == MAX_SAVE_ATTEMPTS) {
                    throw conflict;
                }
            }
        }
    }

    /** Doubles the wait each time and adds up to 20 percent, so that replicas do not retry together. */
    private Duration delayAfter(int attempts) {
        long delay = settings.firstDelay().toMillis() << Math.min(attempts - 1, 20);
        long capped = Math.min(delay, settings.maxDelay().toMillis());
        return Duration.ofMillis(capped + ThreadLocalRandom.current().nextLong(capped / 5 + 1));
    }
}
