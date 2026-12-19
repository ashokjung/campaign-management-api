package com.ashok.campaignmanagementapi.domain.campaign.valueobjects;

import java.util.Objects;
import java.util.UUID;

/**
 * Identity of a message template.
 *
 * @param value underlying identifier
 */
public record TemplateId(UUID value) {

    public TemplateId {
        Objects.requireNonNull(value, "value");
    }

    public static TemplateId newId() {
        return new TemplateId(UUID.randomUUID());
    }
}
