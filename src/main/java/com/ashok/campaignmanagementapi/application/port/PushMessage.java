package com.ashok.campaignmanagementapi.application.port;

import java.util.List;

/**
 * Message for the push notification provider.
 *
 * @param idempotencyKey key that lets the provider ignore a repeated send
 * @param segmentKeys recipient segments at the provider
 * @param title notification title
 * @param body notification text
 */
public record PushMessage(String idempotencyKey, List<String> segmentKeys, String title, String body) {

    public PushMessage {
        segmentKeys = List.copyOf(segmentKeys);
    }
}
