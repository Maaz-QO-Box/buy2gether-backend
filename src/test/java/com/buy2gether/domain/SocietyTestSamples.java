package com.buy2gether.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class SocietyTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    public static Society getSocietySample1() {
        return new Society().id(1L).name("name1").city("city1").address("address1").deliverySlot("deliverySlot1");
    }

    public static Society getSocietySample2() {
        return new Society().id(2L).name("name2").city("city2").address("address2").deliverySlot("deliverySlot2");
    }

    public static Society getSocietyRandomSampleGenerator() {
        return new Society()
            .id(longCount.incrementAndGet())
            .name(UUID.randomUUID().toString())
            .city(UUID.randomUUID().toString())
            .address(UUID.randomUUID().toString())
            .deliverySlot(UUID.randomUUID().toString());
    }
}
