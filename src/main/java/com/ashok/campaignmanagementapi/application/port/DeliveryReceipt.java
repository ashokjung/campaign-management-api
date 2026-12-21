package com.ashok.campaignmanagementapi.application.port;

/**
 * Proof that a provider accepted a message.
 *
 * @param reference reference issued by the provider
 */
public record DeliveryReceipt(String reference) {
}
