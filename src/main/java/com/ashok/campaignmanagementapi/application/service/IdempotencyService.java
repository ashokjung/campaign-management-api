package com.ashok.campaignmanagementapi.application.service;

import java.time.Clock;
import java.time.Instant;
import java.util.Optional;
import java.util.function.Supplier;

import com.ashok.campaignmanagementapi.application.port.IdempotencyStore;
import com.ashok.campaignmanagementapi.application.port.IdempotencyStore.ExistingRecord;
import com.ashok.campaignmanagementapi.application.port.IdempotencyStore.Reservation;
import com.ashok.campaignmanagementapi.application.port.IdempotencyStore.StoredResponse;
import org.springframework.stereotype.Service;

/** Makes sure that a request with an idempotency key runs once, and repeats get its response. */
@Service
public class IdempotencyService {

    private final IdempotencyStore store;
    private final IdempotencySettings settings;
    private final Clock clock;

    public IdempotencyService(IdempotencyStore store, IdempotencySettings settings, Clock clock) {
        this.store = store;
        this.settings = settings;
        this.clock = clock;
    }

    /**
     * Runs a request, or returns the response of the first request with the same key.
     *
     * <p>If the process dies while a request runs, its key is freed after a timeout. A repeat then
     * runs again, and the unique name and the status rules stop it from doing the work twice.
     *
     * @param principal caller, because keys of different callers are independent
     * @param key idempotency key
     * @param requestHash hash of the operation and its body
     * @param request work to run
     * @return the response, and whether it was stored earlier
     */
    public Outcome execute(String principal, String key, String requestHash, Supplier<StoredResponse> request) {
        Instant now = clock.instant();
        Optional<ExistingRecord> existing = store.reserve(
                new Reservation(principal, key, requestHash, now, now.plus(settings.unfinishedTimeout())));
        if (existing.isPresent()) {
            return new Outcome(replay(existing.get(), requestHash), true);
        }
        StoredResponse response;
        try {
            response = request.get();
        } catch (RuntimeException failure) {
            store.release(principal, key);
            throw failure;
        }
        store.complete(principal, key, response, clock.instant().plus(settings.retention()));
        return new Outcome(response, false);
    }

    private static StoredResponse replay(ExistingRecord existing, String requestHash) {
        if (!existing.requestHash().equals(requestHash)) {
            throw new IdempotencyConflictException("IDEMPOTENCY_KEY_REUSED",
                    "This idempotency key was already used for a different request.");
        }
        if (existing.response() == null) {
            throw new IdempotencyConflictException("REQUEST_IN_PROGRESS",
                    "The first request with this idempotency key is still running.");
        }
        return existing.response();
    }

    /**
     * Result of an idempotent request.
     *
     * @param response response to send
     * @param replayed whether it came from an earlier request
     */
    public record Outcome(StoredResponse response, boolean replayed) {
    }
}
