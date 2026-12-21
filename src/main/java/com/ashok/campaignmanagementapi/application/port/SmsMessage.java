package com.ashok.campaignmanagementapi.application.port;

import java.util.List;

/**
 * Message for the Sms provider.
 *
 * @param idempotencyKey key that lets the provider ignore a repeated send
 * @param segmentKeys recipient segments at the provider
 * @param text message text
 */
public record SmsMessage(String idempotencyKey, List<String> segmentKeys, String text) {

    public SmsMessage {
        segmentKeys = List.copyOf(segmentKeys);
    }
}
