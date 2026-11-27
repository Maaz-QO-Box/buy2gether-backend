package com.buy2gether.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class AnnouncementTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    public static Announcement getAnnouncementSample1() {
        return new Announcement().id(1L).text("text1");
    }

    public static Announcement getAnnouncementSample2() {
        return new Announcement().id(2L).text("text2");
    }

    public static Announcement getAnnouncementRandomSampleGenerator() {
        return new Announcement().id(longCount.incrementAndGet()).text(UUID.randomUUID().toString());
    }
}
