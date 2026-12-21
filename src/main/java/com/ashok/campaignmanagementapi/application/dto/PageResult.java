package com.ashok.campaignmanagementapi.application.dto;

import java.util.List;

/**
 * One page of results.
 *
 * @param items items on this page
 * @param page page number, starting at 0
 * @param size requested page size
 * @param totalItems matching items on all pages
 * @param <T> item type
 */
public record PageResult<T>(List<T> items, int page, int size, long totalItems) {

    public PageResult {
        items = List.copyOf(items);
    }

    public int totalPages() {
        return (int) Math.ceilDiv(totalItems, size);
    }
}
