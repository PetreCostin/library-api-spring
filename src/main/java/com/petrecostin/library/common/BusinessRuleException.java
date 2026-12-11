package com.petrecostin.library.common;

/** A valid request that breaks a lending rule (no copies left, loan limit, ...). Maps to 422. */
public class BusinessRuleException extends RuntimeException {

    public BusinessRuleException(String message) {
        super(message);
    }
}
