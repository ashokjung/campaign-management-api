package com.ashok.campaignmanagementapi.application.dto;
import java.time.Instant;
import java.time.ZoneId;

/**
 * A requested publication time.
 *
 * @param publishAt moment to publish
 * @param timeZone zone the planner works in
 */
public record ScheduleSelection(Instant publishAt, ZoneId timeZone) {
}
