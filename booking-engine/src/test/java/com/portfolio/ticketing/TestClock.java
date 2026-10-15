package com.portfolio.ticketing;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;

public final class TestClock extends Clock {
    private Instant currentTime;
    private final ZoneId zone;

    public TestClock() {
        this(Instant.parse("2026-01-01T12:00:00Z"), ZoneId.of("UTC"));
    }

    private TestClock(Instant currentTime, ZoneId zone) {
        this.currentTime = currentTime;
        this.zone = zone;
    }

    public void setTime(Instant currentTime) {
        this.currentTime = currentTime;
    }

    @Override
    public ZoneId getZone() {
        return zone;
    }

    @Override
    public Clock withZone(ZoneId zone) {
        return new TestClock(currentTime, zone);
    }

    @Override
    public Instant instant() {
        return currentTime;
    }
}
