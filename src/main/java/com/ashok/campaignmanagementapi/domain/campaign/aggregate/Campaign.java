package com.ashok.campaignmanagementapi.domain.campaign.aggregate;

import com.ashok.campaignmanagementapi.domain.campaign.entity.CampaignChannel;
import com.ashok.campaignmanagementapi.domain.campaign.events.CampaignChanged;
import com.ashok.campaignmanagementapi.domain.campaign.events.CampaignEvent;
import com.ashok.campaignmanagementapi.domain.campaign.events.CampaignEventType;
import com.ashok.campaignmanagementapi.domain.campaign.events.ChannelDeliveryRequested;
import com.ashok.campaignmanagementapi.domain.campaign.exception.CampaignNotEditableException;
import com.ashok.campaignmanagementapi.domain.campaign.exception.DomainRuleViolationException;
import com.ashok.campaignmanagementapi.domain.campaign.exception.InvalidStatusTransitionException;
import com.ashok.campaignmanagementapi.domain.campaign.valueobjects.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Aggregate root of the campaign context. Every change goes through a method here, so a campaign
 * can never reach an invalid state, whoever calls it.
 *
 * <p>Methods check the status first and the content second, and change nothing when a check fails.
 */
public final class Campaign {

    public static final int MAX_DESCRIPTION_LENGTH = 2000;

    private final CampaignId id;
    private final BusinessUnit businessUnit;
    private final Map<ChannelType, CampaignChannel> channels = new EnumMap<>(ChannelType.class);
    private final Set<AudienceId> audienceIds = new LinkedHashSet<>();
    private final List<CampaignEvent> events = new ArrayList<>();
    private final Long version;
    private CampaignName name;
    private String description;
    private CampaignPeriod period;
    private CampaignStatus status;
    private CampaignSchedule schedule;
    private boolean deleted;
    private AuditInfo audit;

    private Campaign(CampaignState state) {
        this.id = Objects.requireNonNull(state.id(), "id");
        this.businessUnit = Objects.requireNonNull(state.businessUnit(), "businessUnit");
        this.name = Objects.requireNonNull(state.name(), "name");
        this.description = checkedDescription(state.description());
        this.period = Objects.requireNonNull(state.period(), "period");
        this.status = Objects.requireNonNull(state.status(), "status");
        state.channels().forEach(channel -> this.channels.put(channel.type(), channel.copy()));
        this.audienceIds.addAll(state.audienceIds());
        this.schedule = state.schedule();
        this.deleted = state.deleted();
        this.audit = Objects.requireNonNull(state.audit(), "audit");
        this.version = state.version();
    }

    /**
     * Rebuilds a stored campaign without recording events.
     *
     * @param state stored state
     * @return the campaign
     */
    public static Campaign restore(CampaignState state) {
        return new Campaign(state);
    }

    static Campaign create(CampaignState state) {
        Campaign campaign = new Campaign(state);
        campaign.record(CampaignEventType.CREATED, null, null);
        return campaign;
    }

    /**
     * Replaces the editable content.
     *
     * @param content new content
     * @param actor who makes the change
     * @param now current time
     */
    public void update(CampaignContent content, String actor, Instant now) {
        requireNotDeleted();
        if (!status.isEditable()) {
            throw new CampaignNotEditableException(status, "modified");
        }
        String newDescription = checkedDescription(content.description());
        this.name = content.name();
        this.description = newDescription;
        this.period = content.period();
        channels.keySet().retainAll(content.channels().keySet());
        content.channels().forEach(this::useChannel);
        audienceIds.clear();
        audienceIds.addAll(content.audienceIds());
        touch(actor, now);
        record(CampaignEventType.UPDATED, status, null);
    }

    public void activate(String actor, Instant now) {
        requireTransition(CampaignStatus.ACTIVE);
        requireDeliverable(now);
        moveTo(CampaignStatus.ACTIVE, CampaignEventType.ACTIVATED, actor, now, null);
    }

    public void deactivate(String actor, Instant now) {
        requireTransition(CampaignStatus.INACTIVE);
        this.schedule = null;
        moveTo(CampaignStatus.INACTIVE, CampaignEventType.DEACTIVATED, actor, now, null);
    }

    /**
     * Plans the publication. Calling it again on a scheduled campaign moves the plan.
     *
     * @param newSchedule when to publish
     * @param actor who schedules
     * @param now current time
     */
    public void schedule(CampaignSchedule newSchedule, String actor, Instant now) {
        requireTransition(CampaignStatus.SCHEDULED);
        requireDeliverable(now);
        if (!newSchedule.publishAt().isAfter(now)) {
            throw new DomainRuleViolationException("INVALID_SCHEDULE", "The publish time must be in the future.");
        }
        if (!period.contains(newSchedule.publishAt())) {
            throw new DomainRuleViolationException("INVALID_SCHEDULE",
                    "The publish time must fall between the campaign start and end dates.");
        }
        this.schedule = newSchedule;
        moveTo(CampaignStatus.SCHEDULED, CampaignEventType.SCHEDULED, actor, now,
                "Publish at " + newSchedule.publishAt());
    }

    /**
     * Returns a scheduled campaign to INACTIVE because it could not be published when due.
     *
     * @param reason why it could not be published
     * @param actor who reports it
     * @param now current time
     */
    public void missSchedule(String reason, String actor, Instant now) {
        if (status != CampaignStatus.SCHEDULED) {
            throw new InvalidStatusTransitionException(status, CampaignStatus.INACTIVE);
        }
        this.schedule = null;
        moveTo(CampaignStatus.INACTIVE, CampaignEventType.SCHEDULE_MISSED, actor, now, reason);
    }

    /**
     * Starts delivery and requests it for each channel that has not been accepted yet. After a
     * partial failure this sends only the channels that failed.
     *
     * @param actor who publishes
     * @param now current time
     */
    public void publish(String actor, Instant now) {
        requireTransition(CampaignStatus.PUBLISHING);
        requireDeliverable(now);
        moveTo(CampaignStatus.PUBLISHING, CampaignEventType.PUBLISH_REQUESTED, actor, now, null);
        channels.values().stream()
                .filter(channel -> channel.deliveryStatus() != DeliveryStatus.ACCEPTED)
                .forEach(channel -> {
                    channel.awaitDelivery();
                    events.add(new ChannelDeliveryRequested(id, channel.type()));
                });
    }

    /**
     * Records that a provider accepted a channel. A repeated report changes nothing.
     *
     * @param type channel
     * @param reference reference issued by the provider
     * @param actor who reports it
     * @param now current time
     */
    public void recordAccepted(ChannelType type, String reference, String actor, Instant now) {
        if (isAwaiting(type)) {
            channels.get(type).accepted(reference, now);
            finishDelivery(actor, now);
        }
    }

    /**
     * Records that a channel failed for good. A repeated report changes nothing.
     *
     * @param type channel
     * @param actor who reports it
     * @param now current time
     */
    public void recordFailed(ChannelType type, String actor, Instant now) {
        if (isAwaiting(type)) {
            channels.get(type).failed();
            finishDelivery(actor, now);
        }
    }

    public void cancel(String reason, String actor, Instant now) {
        requireTransition(CampaignStatus.CANCELLED);
        this.schedule = null;
        moveTo(CampaignStatus.CANCELLED, CampaignEventType.CANCELLED, actor, now, reason);
    }

    public void delete(String actor, Instant now) {
        requireNotDeleted();
        if (!status.isDeletable()) {
            throw new CampaignNotEditableException(status, "deleted");
        }
        this.deleted = true;
        touch(actor, now);
        record(CampaignEventType.DELETED, status, null);
    }

    /**
     * Tells whether a channel still waits for a provider.
     *
     * @param type channel
     * @return true while the campaign is publishing and the channel has no result
     */
    public boolean isAwaiting(ChannelType type) {
        CampaignChannel channel = channels.get(type);
        return status == CampaignStatus.PUBLISHING
                && channel != null
                && channel.deliveryStatus() == DeliveryStatus.PENDING;
    }

    /**
     * Returns the recorded events and forgets them.
     *
     * @return events in the order they happened
     */
    public List<CampaignEvent> pullEvents() {
        List<CampaignEvent> pulled = List.copyOf(events);
        events.clear();
        return pulled;
    }

    private void finishDelivery(String actor, Instant now) {
        touch(actor, now);
        boolean waiting = channels.values().stream().anyMatch(c -> c.deliveryStatus() == DeliveryStatus.PENDING);
        if (waiting) {
            return;
        }
        List<ChannelType> failed = channels.values().stream()
                .filter(channel -> channel.deliveryStatus() == DeliveryStatus.FAILED)
                .map(CampaignChannel::type)
                .toList();
        if (failed.isEmpty()) {
            moveTo(CampaignStatus.PUBLISHED, CampaignEventType.PUBLISHED, actor, now, null);
        } else {
            moveTo(CampaignStatus.PUBLISH_FAILED, CampaignEventType.PUBLISH_FAILED, actor, now,
                    "Failed channels: " + failed);
        }
    }

    private void useChannel(ChannelType type, TemplateId templateId) {
        CampaignChannel existing = channels.get(type);
        if (existing == null) {
            channels.put(type, CampaignChannel.pending(type, templateId));
        } else {
            existing.useTemplate(templateId);
        }
    }

    private void requireTransition(CampaignStatus target) {
        requireNotDeleted();
        if (!status.canTransitionTo(target)) {
            throw new InvalidStatusTransitionException(status, target);
        }
    }

    private void requireNotDeleted() {
        if (deleted) {
            throw new CampaignNotEditableException(status, "changed after deletion");
        }
    }

    private void requireDeliverable(Instant now) {
        if (channels.isEmpty() || audienceIds.isEmpty()) {
            throw new DomainRuleViolationException("CAMPAIGN_INCOMPLETE",
                    "A campaign needs at least one channel and one audience.");
        }
        if (period.hasEndedBy(now)) {
            throw new DomainRuleViolationException("CAMPAIGN_ENDED", "The campaign period is over.");
        }
    }

    private void moveTo(CampaignStatus target, CampaignEventType type, String actor, Instant now, String detail) {
        CampaignStatus previous = status;
        this.status = target;
        touch(actor, now);
        record(type, previous, detail);
    }

    private void touch(String actor, Instant now) {
        this.audit = audit.changedBy(Objects.requireNonNull(actor, "actor"), Objects.requireNonNull(now, "now"));
    }

    private void record(CampaignEventType type, CampaignStatus previous, String detail) {
        events.add(new CampaignChanged(id, type, previous, status, audit.updatedBy(), audit.updatedAt(), detail));
    }

    private static String checkedDescription(String description) {
        if (description != null && description.length() > MAX_DESCRIPTION_LENGTH) {
            throw new DomainRuleViolationException("INVALID_DESCRIPTION",
                    "A description can have at most " + MAX_DESCRIPTION_LENGTH + " characters.");
        }
        return description;
    }

    public CampaignId id() {
        return id;
    }

    public BusinessUnit businessUnit() {
        return businessUnit;
    }

    public CampaignName name() {
        return name;
    }

    public String description() {
        return description;
    }

    public CampaignPeriod period() {
        return period;
    }

    public CampaignStatus status() {
        return status;
    }

    public List<CampaignChannel> channels() {
        return channels.values().stream().map(CampaignChannel::copy).toList();
    }

    public Set<AudienceId> audienceIds() {
        return Set.copyOf(audienceIds);
    }

    public CampaignSchedule schedule() {
        return schedule;
    }

    public boolean isDeleted() {
        return deleted;
    }

    public AuditInfo audit() {
        return audit;
    }

    public Long version() {
        return version;
    }
}
