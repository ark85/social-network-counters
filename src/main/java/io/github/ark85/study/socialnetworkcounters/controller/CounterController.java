package io.github.ark85.study.socialnetworkcounters.controller;

import io.github.ark85.study.socialnetworkcounters.model.api.request.CounterOperationRequest;
import io.github.ark85.study.socialnetworkcounters.model.api.response.CounterGetResponse;
import io.github.ark85.study.socialnetworkcounters.service.CounterService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(path = "/counter")
@Validated
@AllArgsConstructor
public class CounterController {

    private final CounterService counterService;

    @GetMapping(path = "/{counterName}")
    public ResponseEntity<CounterGetResponse> getCounterCount(
            @PathVariable String counterName, Authentication authentication) {
        return ResponseEntity.ok(counterService.getCounterCount(counterName, authentication.getName()));
    }

    @PostMapping(path = "/operations")
    public ResponseEntity<Void> applyCounterOperation(@RequestBody @Valid CounterOperationRequest counterOperationRequest) {
        counterService.applyCounterOperation(counterOperationRequest);
        return ResponseEntity.ok().build();
    }

    @PostMapping(path = "/operations/{operationId}/compensate")
    public ResponseEntity<Void> compensateCounterOperation(@PathVariable String operationId) {
        counterService.compensateCounterOperation(operationId);
        return ResponseEntity.ok().build();
    }
}
