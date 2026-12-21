package com.ashok.campaignmanagementapi.application.dto;

import java.util.List;

/**
 * Requested page.
 *
 * @param page page number, starting at 0
 * @param size items in a page
 * @param sort sort order, most significant first
 */
public record PageQuery(int page, int size, List<SortOrder> sort) {

    public PageQuery {
        sort = List.copyOf(sort);
    }

    /** Fields a client may sort by. */
    public enum SortField {
        NAME("name"),
        STATUS("status"),
        START_DATE("startAt"),
        END_DATE("endAt"),
        CREATED_AT("createdAt"),
        UPDATED_AT("updatedAt");

        private final String attribute;

        SortField(String attribute) {
            this.attribute = attribute;
        }

        public String attribute() {
            return attribute;
        }
    }

    /**
     * One sort instruction.
     *
     * @param field field to sort by
     * @param descending whether larger values come first
     */
    public record SortOrder(SortField field, boolean descending) {
    }
}
