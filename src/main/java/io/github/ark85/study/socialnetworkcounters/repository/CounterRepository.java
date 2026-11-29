package io.github.ark85.study.socialnetworkcounters.repository;

import io.github.ark85.study.socialnetworkcounters.configuration.RedisConfiguration;
import io.github.ark85.study.socialnetworkcounters.configuration.RedisProperties;
import io.github.ark85.study.socialnetworkcounters.model.CounterOperationChange;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Repository;
import tools.jackson.databind.json.JsonMapper;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

@Repository
public class CounterRepository {

    private final RedisTemplate<String, String> writeRedisTemplate;
    private final RedisTemplate<String, String> readRedisTemplate;
    private final RedisProperties redisProperties;
    private final JsonMapper jsonMapper;

    public CounterRepository(
            @Qualifier(RedisConfiguration.WRITE_REDIS_TEMPLATE) RedisTemplate<String, String> writeRedisTemplate,
            @Qualifier(RedisConfiguration.READ_REDIS_TEMPLATE) RedisTemplate<String, String> readRedisTemplate,
            RedisProperties redisProperties,
            JsonMapper jsonMapper) {
        this.writeRedisTemplate = writeRedisTemplate;
        this.readRedisTemplate = readRedisTemplate;
        this.redisProperties = redisProperties;
        this.jsonMapper = jsonMapper;
    }

    public long getCounterValue(String counterKey) {
        String counterValue = readRedisTemplate.opsForValue().get(counterKey);
        if (counterValue == null) {
            return 0L;
        }
        return Long.parseLong(counterValue);
    }

    public void applyCounterOperation(String operationRecordKey, List<CounterOperationChange> counterOperationChanges) {
        String applyCounterOperationFunction = "apply_counter_operation";
        String counterUpdatesJson = jsonMapper.writeValueAsString(counterOperationChanges);
        String operationRecordTimeToLiveSeconds = Long.toString(getOperationRecordTimeToLiveSeconds());
        callCounterFunction(
                applyCounterOperationFunction,
                operationRecordKey,
                List.of(counterUpdatesJson, operationRecordTimeToLiveSeconds)
        );
    }

    public void compensateCounterOperation(String operationRecordKey) {
        String compensateCounterOperationFunction = "compensate_counter_operation";
        String operationRecordTimeToLiveSeconds = Long.toString(getOperationRecordTimeToLiveSeconds());
        callCounterFunction(
                compensateCounterOperationFunction,
                operationRecordKey,
                List.of(operationRecordTimeToLiveSeconds)
        );
    }

    private void callCounterFunction(String functionName, String operationRecordKey, List<String> functionArguments) {
        int operationRecordKeyCount = 1;
        List<String> commandParts = new ArrayList<>();
        commandParts.add(functionName);
        commandParts.add(Integer.toString(operationRecordKeyCount));
        commandParts.add(operationRecordKey);
        commandParts.addAll(functionArguments);

        List<byte[]> encodedCommandParts = new ArrayList<>();
        for (String commandPart : commandParts) {
            encodedCommandParts.add(encode(commandPart));
        }
        writeRedisTemplate.execute((RedisCallback<Object>) connection ->
                connection.execute("FCALL", encodedCommandParts.toArray(byte[][]::new)));
    }

    private byte[] encode(String value) {
        return value.getBytes(StandardCharsets.UTF_8);
    }

    private long getOperationRecordTimeToLiveSeconds() {
        return Duration.ofHours(redisProperties.getOperationRecordTimeToLiveHours()).toSeconds();
    }

}
