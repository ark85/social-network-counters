package io.github.ark85.study.socialnetworkcounters.exception;

import lombok.Getter;

@Getter
public class UnknownCounterOperationException extends RuntimeException {
    private final String operation;

    public UnknownCounterOperationException(String operation) {
        super("Unknown counter operation: " + operation);
        this.operation = operation;
    }
}
