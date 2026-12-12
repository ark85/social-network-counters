package io.github.ark85.study.socialnetworkcounters.model;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class CounterOperationChange {
    private final String counterKey;
    private final String operationName;
    private final long value;
}
