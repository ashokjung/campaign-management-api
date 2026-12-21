package com.ashok.campaignmanagementapi.application.service;


import com.ashok.campaignmanagementapi.domain.campaign.exception.DomainException;

/** An idempotency key was reused for a different request, or its first request is still running. */
public class IdempotencyConflictException extends DomainException {

    private static final long serialVersionUID = 1L;

    public IdempotencyConflictException(String code, String message) {
        super(DomainException.Category.CONFLICT, code, message);
    }
}
