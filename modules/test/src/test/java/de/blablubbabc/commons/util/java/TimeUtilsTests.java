package de.blablubbabc.commons.util.java;

import java.time.Duration;
import java.time.temporal.ChronoUnit;

import org.junit.Assert;
import org.junit.Test;

public class TimeUtilsTests {

	@Test
	public void testGetDurationString() {
		Duration duration = Duration.ofDays(2).plusHours(3).plusMinutes(4).plusSeconds(5);
		Assert.assertEquals("2d 3h 4m", TimeUtils.getDurationString(duration, ChronoUnit.MINUTES));
		Assert.assertEquals("2d", TimeUtils.getDurationString(duration, ChronoUnit.DAYS));
		Assert.assertEquals(
				"<1h",
				TimeUtils.getDurationString(Duration.ofMinutes(5), ChronoUnit.HOURS)
		);
	}

	@Test
	public void testGetDurationStringMillis() {
		Assert.assertEquals(
				"850ms",
				TimeUtils.getDurationString(Duration.ofMillis(850), ChronoUnit.MILLIS)
		);
		Assert.assertEquals(
				"12s 300ms",
				TimeUtils.getDurationString(Duration.ofMillis(12_300), ChronoUnit.MILLIS)
		);
		Assert.assertEquals("12s 300ms", TimeUtils.getDurationString(Duration.ofMillis(12_300)));
		Assert.assertEquals(
				"2m 5s",
				TimeUtils.getDurationString(Duration.ofSeconds(125), ChronoUnit.MILLIS)
		);
		Assert.assertEquals(
				"-1s 5ms",
				TimeUtils.getDurationString(Duration.ofMillis(-1005), ChronoUnit.MILLIS)
		);
		Assert.assertEquals("0ms", TimeUtils.getDurationString(Duration.ZERO, ChronoUnit.MILLIS));
		Assert.assertEquals(
				"<1ms",
				TimeUtils.getDurationString(Duration.ofNanos(500), ChronoUnit.MILLIS)
		);
	}

	@Test
	public void testGetDurationStringSeconds() {
		Assert.assertEquals(
				"12s",
				TimeUtils.getDurationString(Duration.ofMillis(12_300), ChronoUnit.SECONDS)
		);
		Assert.assertEquals(
				"<1s",
				TimeUtils.getDurationString(Duration.ofMillis(850), ChronoUnit.SECONDS)
		);
	}

	@Test
	public void testGetDurationStringUnsupportedUnit() {
		Assert.assertThrows(
				IllegalArgumentException.class,
				() -> TimeUtils.getDurationString(Duration.ZERO, ChronoUnit.NANOS)
		);
	}
}
