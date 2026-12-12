package io.github.ark85.study.socialnetworkcounters.model;

import io.github.ark85.study.socialnetworkcounters.exception.UnknownCounterOperationException;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum CounterUpdateOperation {
    ADD("add"),
    SET("set");

    private final String operationName;

    public static CounterUpdateOperation from(String operationName) {
        for (CounterUpdateOperation knownOperation : values()) {
            if (knownOperation.operationName.equals(operationName)) {
                return knownOperation;
            }
        }
        throw new UnknownCounterOperationException(operationName);
    }
}
