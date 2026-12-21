package com.ashok.campaignmanagementapi.application.port;

/** Sends push notification campaigns through an external provider. */
public interface PushNotificationProviderPort {

    /**
     * Sends a message.
     *
     * @param message message to send
     * @return receipt of the provider
     * @throws DeliveryProviderException when the provider does not accept it
     */
    DeliveryReceipt send(PushMessage message);
}
