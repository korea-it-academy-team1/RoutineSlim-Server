package org.routineslim.domain.auth.exception;

public class InvalidVerificationCodeException extends IllegalArgumentException {

    public InvalidVerificationCodeException(String message) {
        super(message);
    }
}