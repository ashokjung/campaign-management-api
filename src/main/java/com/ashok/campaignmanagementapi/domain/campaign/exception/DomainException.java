package com.ashok.campaignmanagementapi.domain.campaign.exception;

/** Base of every business failure. The category tells outer layers how to report it. */
public abstract class DomainException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /** Kind of failure, independent of any transport protocol. */
    public enum Category {
        NOT_FOUND,
        CONFLICT,
        RULE_VIOLATION
    }

    private final Category category;
    private final String code;

    protected DomainException(Category category, String code, String message) {
        super(message);
        this.category = category;
        this.code = code;
    }

    public Category category() {
        return category;
    }

    public String code() {
        return code;
    }
}