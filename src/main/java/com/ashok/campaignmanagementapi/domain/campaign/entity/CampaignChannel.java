package com.ashok.campaignmanagementapi.domain.campaign.entity;

import com.ashok.campaignmanagementapi.domain.campaign.valueobjects.ChannelType;
import com.ashok.campaignmanagementapi.domain.campaign.valueobjects.DeliveryStatus;
import com.ashok.campaignmanagementapi.domain.campaign.valueobjects.TemplateId;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * One delivery channel of a campaign. It is changed only through the Campaign aggregate, which
 * hands out copies.
 */
public final class CampaignChannel {

    private final UUID id;
    private final ChannelType type;
    private TemplateId templateId;
    private DeliveryStatus deliveryStatus;
    private String providerReference;
    private Instant deliveredAt;

    public CampaignChannel(UUID id, ChannelType type, TemplateId templateId, DeliveryStatus deliveryStatus,
                           String providerReference, Instant deliveredAt) {
        this.id = Objects.requireNonNull(id, "id");
        this.type = Objects.requireNonNull(type, "type");
        this.templateId = Objects.requireNonNull(templateId, "templateId");
        this.deliveryStatus = Objects.requireNonNull(deliveryStatus, "deliveryStatus");
        this.providerReference = providerReference;
        this.deliveredAt = deliveredAt;
    }

    public static CampaignChannel pending(ChannelType type, TemplateId templateId) {
        return new CampaignChannel(UUID.randomUUID(), type, templateId, DeliveryStatus.PENDING, null, null);
    }

    public CampaignChannel copy() {
        return new CampaignChannel(id, type, templateId, deliveryStatus, providerReference, deliveredAt);
    }

    public void useTemplate(TemplateId newTemplate) {
        this.templateId = Objects.requireNonNull(newTemplate, "newTemplate");
    }

    public void awaitDelivery() {
        this.deliveryStatus = DeliveryStatus.PENDING;
    }

    public void accepted(String reference, Instant when) {
        this.deliveryStatus = DeliveryStatus.ACCEPTED;
        this.providerReference = reference;
        this.deliveredAt = when;
    }

    public void failed() {
        this.deliveryStatus = DeliveryStatus.FAILED;
    }

    public UUID id() {
        return id;
    }

    public ChannelType type() {
        return type;
    }

    public TemplateId templateId() {
        return templateId;
    }

    public DeliveryStatus deliveryStatus() {
        return deliveryStatus;
    }

    public String providerReference() {
        return providerReference;
    }

    public Instant deliveredAt() {
        return deliveredAt;
    }
}
