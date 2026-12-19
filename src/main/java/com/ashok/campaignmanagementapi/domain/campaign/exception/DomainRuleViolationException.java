package com.ashok.campaignmanagementapi.domain.campaign.exception;

/** A well-formed request that breaks a business rule. */
public class DomainRuleViolationException extends DomainException {

    private static final long serialVersionUID = 1L;

    public DomainRuleViolationException(String code, String message) {
        super(Category.RULE_VIOLATION, code, message);
    }
}