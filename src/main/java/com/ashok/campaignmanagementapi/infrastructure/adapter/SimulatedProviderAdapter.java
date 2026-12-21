package com.ashok.campaignmanagementapi.infrastructure.adapter;

import com.ashok.campaignmanagementapi.application.port.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Accepts every message without sending it. For local development only. */
public class SimulatedProviderAdapter
        implements EmailProviderPort, SmsProviderPort, PushNotificationProviderPort {

    private static final Logger LOG = LoggerFactory.getLogger(SimulatedProviderAdapter.class);

    @Override
    public DeliveryReceipt send(EmailMessage message) {
        return accept("email", message.idempotencyKey(), message.segmentKeys().size());
    }

    @Override
    public DeliveryReceipt send(SmsMessage message) {
        return accept("SMS", message.idempotencyKey(), message.segmentKeys().size());
    }

    @Override
    public DeliveryReceipt send(PushMessage message) {
        return accept("push", message.idempotencyKey(), message.segmentKeys().size());
    }

    private static DeliveryReceipt accept(String channel, String idempotencyKey, int segments) {
        LOG.info("Simulated {} delivery {} to {} segment(s)", channel, idempotencyKey, segments);
        return new DeliveryReceipt("simulated-" + idempotencyKey);
    }
}
