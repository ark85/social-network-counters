package io.github.ark85.study.socialnetworkcounters.configuration;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "redis")
@Data
public class RedisProperties {
    private String writeHost;
    private int writePort;
    private String readHost;
    private int readPort;
    private Integer operationRecordTimeToLiveHours = 24;
}
