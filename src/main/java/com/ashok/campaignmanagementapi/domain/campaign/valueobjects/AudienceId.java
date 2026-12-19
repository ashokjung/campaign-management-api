package com.ashok.campaignmanagementapi.domain.campaign.valueobjects;


import java.util.Objects;
import java.util.UUID;

/**
 * Identity of an audience.
 *
 * @param value underlying identifier
 */
public record AudienceId(UUID value) {

    public AudienceId {
        Objects.requireNonNull(value, "value");
    }

    public static AudienceId newId() {
        return new AudienceId(UUID.randomUUID());
    }
}
