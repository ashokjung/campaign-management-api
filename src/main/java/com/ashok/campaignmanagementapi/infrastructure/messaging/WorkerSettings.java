package com.ashok.campaignmanagementapi.infrastructure.messaging;

import java.time.Duration;

/**
 * Settings of the background workers.
 *
 * @param batchSize most items handled in one run
 * @param lease how long a worker owns a claimed event
 */
public record WorkerSettings(int batchSize, Duration lease) {
}
