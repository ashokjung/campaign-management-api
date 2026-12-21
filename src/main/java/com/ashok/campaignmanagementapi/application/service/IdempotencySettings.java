package com.ashok.campaignmanagementapi.application.service;

import java.time.Duration;

/**
 * Lifetimes of idempotency keys.
 *
 * @param retention how long a response can be replayed
 * @param unfinishedTimeout when an unfinished request no longer blocks its key
 */
public record IdempotencySettings(Duration retention, Duration unfinishedTimeout) {
}
