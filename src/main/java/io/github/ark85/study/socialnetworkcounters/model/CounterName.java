package io.github.ark85.study.socialnetworkcounters.model;

import io.github.ark85.study.socialnetworkcounters.exception.UnknownCounterNameException;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum CounterName {
    UNREAD_MESSAGES("unread-messages");

    private final String counterName;

    public static CounterName from(String counterName) {
        for (CounterName knownCounterName : values()) {
            if (knownCounterName.counterName.equals(counterName)) {
                return knownCounterName;
            }
        }
        throw new UnknownCounterNameException(counterName);
    }
}
