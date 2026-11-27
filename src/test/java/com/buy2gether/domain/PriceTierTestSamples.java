package com.buy2gether.domain;

import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;

public class PriceTierTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    public static PriceTier getPriceTierSample1() {
        return new PriceTier().id(1L);
    }

    public static PriceTier getPriceTierSample2() {
        return new PriceTier().id(2L);
    }

    public static PriceTier getPriceTierRandomSampleGenerator() {
        return new PriceTier().id(longCount.incrementAndGet());
    }
}
