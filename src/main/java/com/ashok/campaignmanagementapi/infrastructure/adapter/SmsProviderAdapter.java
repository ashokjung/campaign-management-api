package com.ashok.campaignmanagementapi.infrastructure.adapter;

import com.ashok.campaignmanagementapi.application.port.DeliveryReceipt;
import com.ashok.campaignmanagementapi.application.port.SmsMessage;
import com.ashok.campaignmanagementapi.application.port.SmsProviderPort;

import java.util.List;

/** Translates SMS messages into the provider's request format. Adapter pattern. */
public class SmsProviderAdapter implements SmsProviderPort {

    private final ProviderHttpClient client;

    public SmsProviderAdapter(ProviderHttpClient client) {
        this.client = client;
    }

    @Override
    public DeliveryReceipt send(SmsMessage message) {
        return client.send(message.idempotencyKey(), new Payload(message.segmentKeys(), message.text()));
    }

    /**
     * Request body of the SMS provider.
     *
     * @param segments recipient segments
     * @param text message text
     */
    record Payload(List<String> segments, String text) {
    }
}