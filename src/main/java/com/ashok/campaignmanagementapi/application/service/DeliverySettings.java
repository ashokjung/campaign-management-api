package com.ashok.campaignmanagementapi.application.service;
import java.time.Duration;

/**
 * Limits for repeated delivery attempts.
 *
 * @param maxAttempts attempts before a channel is marked failed
 * @param firstDelay wait after the first failed attempt, doubled each time
 * @param maxDelay longest wait between attempts
 */
public record DeliverySettings(int maxAttempts, Duration firstDelay, Duration maxDelay) {
}
