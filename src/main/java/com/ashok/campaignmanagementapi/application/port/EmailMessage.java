package com.ashok.campaignmanagementapi.application.port;

import java.util.List;

/**
 * Message for the Email provider.
 *
 * @param idempotencyKey key that lets the provider ignore a repeated send
 * @param segmentKeys recipient segments at the provider
 * @param subject subject line
 * @param body message text
 */
public record EmailMessage(String idempotencyKey, List<String> segmentKeys, String subject, String body) {

    public EmailMessage {
        segmentKeys = List.copyOf(segmentKeys);
    }
}
