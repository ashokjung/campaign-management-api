package com.ashok.campaignmanagementapi.infrastructure.adapter;

import com.ashok.campaignmanagementapi.application.port.DeliveryReceipt;
import com.ashok.campaignmanagementapi.application.port.PushMessage;
import com.ashok.campaignmanagementapi.application.port.PushNotificationProviderPort;

import java.util.List;

/** Translates push notification messages into the provider's request format. Adapter pattern. */
public class PushNotificationProviderAdapter implements PushNotificationProviderPort {

    private final ProviderHttpClient client;

    public PushNotificationProviderAdapter(ProviderHttpClient client) {
        this.client = client;
    }

    @Override
    public DeliveryReceipt send(PushMessage message) {
        return client.send(message.idempotencyKey(),
                new Payload(message.segmentKeys(), message.title(), message.body()));
    }

    /**
     * Request body of the push notification provider.
     *
     * @param topics recipient topics
     * @param title title
     * @param body text
     */
    record Payload(List<String> topics, String title, String body) {
    }
}
