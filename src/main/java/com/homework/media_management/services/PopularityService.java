package com.homework.media_management.services;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PopularityService {

    private static final int LIMIT = 10;
    private static final RedisScript<Long> RECORD_VIEW = RedisScript.of("""
            if redis.call('EXISTS', KEYS[2]) == 1 then
                return 0
            end
            redis.call('ZINCRBY', KEYS[1], 1, ARGV[1])
            redis.call('EXPIRE', KEYS[1], 7200)
            return 1
            """, Long.class);
    private static final RedisScript<Long> REMOVE = RedisScript.of("""
            redis.call('SET', KEYS[2], '1', 'EX', 7200)
            return redis.call('ZREM', KEYS[1], ARGV[1])
            """, Long.class);

    private final StringRedisTemplate redis;
    private final Clock clock;

    public void recordView(ContentType type, long id) {
        String member = member(type, id);
        redis.execute(RECORD_VIEW, List.of(key(hourStart()), deletedKey(member)), member);
    }

    public void remove(ContentType type, long id) {
        String member = member(type, id);
        redis.execute(REMOVE, List.of(key(hourStart()), deletedKey(member)), member);
    }

    public Ranking top() {
        Instant start = hourStart();
        var scores = redis.opsForZSet().reverseRangeWithScores(key(start), 0, LIMIT - 1);
        List<Entry> items = scores.stream().map(tuple -> {
            String[] parts = tuple.getValue().split(":", 2);
            return new Entry(ContentType.valueOf(parts[0]), Long.parseLong(parts[1]), tuple.getScore().longValue());
        }).toList();
        return new Ranking(start, start.plus(1, ChronoUnit.HOURS), items);
    }

    private Instant hourStart() {
        return clock.instant().truncatedTo(ChronoUnit.HOURS);
    }

    private static String key(Instant hourStart) {
        return "media:views:" + hourStart.getEpochSecond();
    }

    private static String deletedKey(String member) {
        return "media:views:deleted:" + member;
    }

    private static String member(ContentType type, long id) {
        return type.name() + ":" + id;
    }

    public enum ContentType {
        ARTICLE, VIDEO, PODCAST
    }

    public record Entry(ContentType type, long id, long views) {
    }

    public record Ranking(Instant hourStart, Instant hourEnd, List<Entry> items) {
    }

}
