package com.ashok.campaignmanagementapi.application.port;

/** Sends email campaigns through an external provider. */
public interface EmailProviderPort {

    /**
     * Sends a message.
     *
     * @param message message to send
     * @return receipt of the provider
     * @throws DeliveryProviderException when the provider does not accept it
     */
    DeliveryReceipt send(EmailMessage message);
}
