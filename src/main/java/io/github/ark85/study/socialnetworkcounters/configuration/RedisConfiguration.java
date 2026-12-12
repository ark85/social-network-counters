package io.github.ark85.study.socialnetworkcounters.configuration;

import io.lettuce.core.ClientOptions;
import io.lettuce.core.MaintNotificationsConfig;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceClientConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.RedisSerializer;

@Configuration
public class RedisConfiguration {

    public static final String WRITE_REDIS_TEMPLATE = "writeRedisTemplate";
    public static final String READ_REDIS_TEMPLATE = "readRedisTemplate";

    @Bean
    @Primary
    public RedisConnectionFactory writeRedisConnectionFactory(RedisProperties redisProperties) {
        return createConnectionFactory(redisProperties.getWriteHost(), redisProperties.getWritePort());
    }

    @Bean
    public RedisConnectionFactory readRedisConnectionFactory(RedisProperties redisProperties) {
        return createConnectionFactory(redisProperties.getReadHost(), redisProperties.getReadPort());
    }

    @Bean(name = WRITE_REDIS_TEMPLATE)
    @Primary
    public RedisTemplate<String, String> writeRedisTemplate(
            @Qualifier("writeRedisConnectionFactory") RedisConnectionFactory writeRedisConnectionFactory) {
        return createRedisTemplate(writeRedisConnectionFactory);
    }

    @Bean(name = READ_REDIS_TEMPLATE)
    public RedisTemplate<String, String> readRedisTemplate(
            @Qualifier("readRedisConnectionFactory") RedisConnectionFactory readRedisConnectionFactory) {
        return createRedisTemplate(readRedisConnectionFactory);
    }

    private LettuceConnectionFactory createConnectionFactory(String host, int port) {
        RedisStandaloneConfiguration standaloneConfiguration = new RedisStandaloneConfiguration(host, port);
        LettuceClientConfiguration clientConfiguration = LettuceClientConfiguration.builder()
                .clientOptions(ClientOptions.builder()
                        .maintNotificationsConfig(MaintNotificationsConfig.disabled())
                        .build())
                .build();
        return new LettuceConnectionFactory(standaloneConfiguration, clientConfiguration);
    }

    private RedisTemplate<String, String> createRedisTemplate(RedisConnectionFactory connectionFactory) {
        RedisTemplate<String, String> redisTemplate = new RedisTemplate<>();
        redisTemplate.setConnectionFactory(connectionFactory);
        redisTemplate.setKeySerializer(RedisSerializer.string());
        redisTemplate.setValueSerializer(RedisSerializer.string());
        return redisTemplate;
    }
}
