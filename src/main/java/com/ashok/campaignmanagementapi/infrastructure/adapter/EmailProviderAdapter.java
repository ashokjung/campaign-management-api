package com.ashok.campaignmanagementapi.infrastructure.adapter;

import com.ashok.campaignmanagementapi.application.port.DeliveryReceipt;
import com.ashok.campaignmanagementapi.application.port.EmailMessage;
import com.ashok.campaignmanagementapi.application.port.EmailProviderPort;

import java.util.List;

/** Translates email messages into the provider's request format. Adapter pattern. */
public class EmailProviderAdapter implements EmailProviderPort {

    private final ProviderHttpClient client;

    public EmailProviderAdapter(ProviderHttpClient client) {
        this.client = client;
    }

    @Override
    public DeliveryReceipt send(EmailMessage message) {
        return client.send(message.idempotencyKey(),
                new Payload(message.segmentKeys(), message.subject(), message.body()));
    }

    /**
     * Request body of the email provider.
     *
     * @param segments recipient segments
     * @param subject subject line
     * @param html message body
     */
    record Payload(List<String> segments, String subject, String html) {
    }
}
