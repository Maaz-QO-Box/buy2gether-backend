package com.buy2gether.domain;

import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class PricePlanTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));
    private static final AtomicInteger intCount = new AtomicInteger(random.nextInt() + (2 * Short.MAX_VALUE));

    public static PricePlan getPricePlanSample1() {
        return new PricePlan().id(1L).months(1);
    }

    public static PricePlan getPricePlanSample2() {
        return new PricePlan().id(2L).months(2);
    }

    public static PricePlan getPricePlanRandomSampleGenerator() {
        return new PricePlan().id(longCount.incrementAndGet()).months(intCount.incrementAndGet());
    }
}
