package com.ashok.campaignmanagementapi.application.port;

/** Sends SMS campaigns through an external provider. */
public interface SmsProviderPort {

    /**
     * Sends a message.
     *
     * @param message message to send
     * @return receipt of the provider
     * @throws DeliveryProviderException when the provider does not accept it
     */
    DeliveryReceipt send(SmsMessage message);
}
