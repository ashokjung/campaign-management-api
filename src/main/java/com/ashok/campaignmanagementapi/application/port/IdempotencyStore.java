package com.ashok.campaignmanagementapi.application.port;

import java.time.Instant;
import java.util.Optional;

/** Remembers the responses of requests that carried an idempotency key. */
public interface IdempotencyStore {

    /**
     * Reserves a key unless it is already in use.
     *
     * @param reservation key to reserve
     * @return empty when the key was free and is now reserved, otherwise the existing record
     */
    Optional<ExistingRecord> reserve(Reservation reservation);

    void complete(String principal, String key, StoredResponse response, Instant expiresAt);

    void release(String principal, String key);

    int deleteExpired(Instant now);

    /**
     * A request that wants to own a key.
     *
     * @param principal caller
     * @param key idempotency key
     * @param requestHash hash of the operation and its body
     * @param now current time
     * @param expiresAt when an unfinished reservation is given up
     */
    record Reservation(String principal, String key, String requestHash, Instant now, Instant expiresAt) {
    }

    /**
     * A key that is already in use.
     *
     * @param requestHash hash of the first request
     * @param response stored response, or null while the first request is running
     */
    record ExistingRecord(String requestHash, StoredResponse response) {
    }

    /**
     * A response that can be sent again.
     *
     * @param status HTTP status
     * @param location value of the Location header, or null
     * @param body JSON body
     */
    record StoredResponse(int status, String location, String body) {
    }
}
