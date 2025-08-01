package com.writerbubble.draftcircle.config;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;

@TestConfiguration
public class TestConfig {
    @Bean(name = "testClock")
    @Primary
    Clock getClock() {
        return Clock.fixed(Instant.parse("2025-01-01T00:00:00.000Z"), ZoneId.of("GMT"));
    }
}
