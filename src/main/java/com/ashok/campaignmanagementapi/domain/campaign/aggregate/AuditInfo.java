package com.ashok.campaignmanagementapi.domain.campaign.aggregate;

import java.time.Instant;

/**
 * Who created and last changed an aggregate, and when.
 *
 * @param createdAt creation time
 * @param createdBy creator
 * @param updatedAt time of the last change
 * @param updatedBy author of the last change
 */
public record AuditInfo(Instant createdAt, String createdBy, Instant updatedAt, String updatedBy) {

    static AuditInfo createdBy(String actor, Instant now) {
        return new AuditInfo(now, actor, now, actor);
    }

    AuditInfo changedBy(String actor, Instant now) {
        return new AuditInfo(createdAt, createdBy, now, actor);
    }
}
