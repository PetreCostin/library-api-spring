package com.petrecostin.library.common;

/** The request conflicts with existing data (duplicate ISBN, email, ...). Maps to 409. */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
