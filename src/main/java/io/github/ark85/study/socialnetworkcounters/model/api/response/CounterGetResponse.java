package io.github.ark85.study.socialnetworkcounters.model.api.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CounterGetResponse {
    private String counterName;
    private long counterValue;
}
