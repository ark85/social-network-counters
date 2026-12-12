package io.github.ark85.study.socialnetworkcounters.exception;

import lombok.Getter;

@Getter
public class UnknownCounterNameException extends RuntimeException {
    private final String counterName;

    public UnknownCounterNameException(String counterName) {
        super("Unknown counter name: " + counterName);
        this.counterName = counterName;
    }
}
