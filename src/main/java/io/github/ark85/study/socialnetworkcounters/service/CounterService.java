package io.github.ark85.study.socialnetworkcounters.service;

import io.github.ark85.study.socialnetworkcounters.model.CounterName;
import io.github.ark85.study.socialnetworkcounters.model.CounterOperationChange;
import io.github.ark85.study.socialnetworkcounters.model.CounterUpdateOperation;
import io.github.ark85.study.socialnetworkcounters.model.api.request.CounterOperationRequest;
import io.github.ark85.study.socialnetworkcounters.model.api.request.CounterUpdateRequest;
import io.github.ark85.study.socialnetworkcounters.model.api.response.CounterGetResponse;
import io.github.ark85.study.socialnetworkcounters.repository.CounterRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@AllArgsConstructor
public class CounterService {

    private final CounterRepository counterRepository;

    public CounterGetResponse getCounterCount(String counterName, String userId) {
        CounterName resolvedCounterName = CounterName.from(counterName);
        long counterValue = Math.max(0L, counterRepository.getCounterValue(buildCounterKey(resolvedCounterName, userId)));
        return new CounterGetResponse(resolvedCounterName.getCounterName(), counterValue);
    }

    public void applyCounterOperation(CounterOperationRequest counterOperationRequest) {
        List<CounterOperationChange> counterOperationChanges = new ArrayList<>();
        for (CounterUpdateRequest counterUpdateRequest : counterOperationRequest.getUpdates()) {
            CounterName resolvedCounterName = CounterName.from(counterUpdateRequest.getCounterName());
            CounterUpdateOperation counterUpdateOperation = CounterUpdateOperation.from(counterUpdateRequest.getOperationName());
            counterOperationChanges.add(new CounterOperationChange(
                    buildCounterKey(resolvedCounterName, counterUpdateRequest.getEntityId()),
                    counterUpdateOperation.getOperationName(),
                    counterUpdateRequest.getValue()
            ));
        }
        counterRepository.applyCounterOperation(
                buildOperationRecordKey(counterOperationRequest.getOperationId()),
                counterOperationChanges
        );
    }

    public void compensateCounterOperation(String operationId) {
        counterRepository.compensateCounterOperation(buildOperationRecordKey(operationId));
    }

    private String buildCounterKey(CounterName counterName, String entityId) {
        return counterName.getCounterName() + ":" + entityId;
    }

    private String buildOperationRecordKey(String operationId) {
        return "operation:" + operationId;
    }
}
