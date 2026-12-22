package com.homework.media_management.config;

import com.homework.media_management.dto.ArticleDto;
import com.homework.media_management.dto.PodcastDto;
import com.homework.media_management.dto.VideoDto;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.JacksonJsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext.SerializationPair;

import java.time.Clock;
import java.time.Duration;

@Configuration(proxyBeanMethods = false)
@EnableCaching
public class RedisConfiguration {

    @Bean
    Clock clock() {
        return Clock.systemUTC();
    }

    @Bean
    RedisCacheManager cacheManager(RedisConnectionFactory connectionFactory) {
        return RedisCacheManager.builder(connectionFactory)
                .transactionAware()
                .withCacheConfiguration("articles", detailsCache(ArticleDto.Response.class))
                .withCacheConfiguration("videos", detailsCache(VideoDto.Response.class))
                .withCacheConfiguration("podcasts", detailsCache(PodcastDto.Response.class))
                .disableCreateOnMissingCache()
                .build();
    }

    private RedisCacheConfiguration detailsCache(Class<?> responseType) {
        return RedisCacheConfiguration.defaultCacheConfig()
                .prefixCacheNameWith("media:cache:")
                .entryTtl(Duration.ofMinutes(5))
                .disableCachingNullValues()
                .serializeValuesWith(SerializationPair.fromSerializer(new JacksonJsonRedisSerializer<>(responseType)));
    }

}
