package com.buy2gether.domain;

import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;

public class PriceEventTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    public static PriceEvent getPriceEventSample1() {
        return new PriceEvent().id(1L);
    }

    public static PriceEvent getPriceEventSample2() {
        return new PriceEvent().id(2L);
    }

    public static PriceEvent getPriceEventRandomSampleGenerator() {
        return new PriceEvent().id(longCount.incrementAndGet());
    }
}
