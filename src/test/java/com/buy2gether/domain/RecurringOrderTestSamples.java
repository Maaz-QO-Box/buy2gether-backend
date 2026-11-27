package com.buy2gether.domain;

import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;

public class RecurringOrderTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    public static RecurringOrder getRecurringOrderSample1() {
        return new RecurringOrder().id(1L);
    }

    public static RecurringOrder getRecurringOrderSample2() {
        return new RecurringOrder().id(2L);
    }

    public static RecurringOrder getRecurringOrderRandomSampleGenerator() {
        return new RecurringOrder().id(longCount.incrementAndGet());
    }
}
