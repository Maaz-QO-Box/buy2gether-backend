package com.buy2gether.domain;

import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;

public class OrderLineTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    public static OrderLine getOrderLineSample1() {
        return new OrderLine().id(1L);
    }

    public static OrderLine getOrderLineSample2() {
        return new OrderLine().id(2L);
    }

    public static OrderLine getOrderLineRandomSampleGenerator() {
        return new OrderLine().id(longCount.incrementAndGet());
    }
}
