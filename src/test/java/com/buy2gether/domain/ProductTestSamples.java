package com.buy2gether.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class ProductTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    public static Product getProductSample1() {
        return new Product()
            .id(1L)
            .name("name1")
            .nameTe("nameTe1")
            .nameHi("nameHi1")
            .nameKn("nameKn1")
            .nameTa("nameTa1")
            .hsnCode("hsnCode1")
            .imageKey("imageKey1")
            .keywords("keywords1");
    }

    public static Product getProductSample2() {
        return new Product()
            .id(2L)
            .name("name2")
            .nameTe("nameTe2")
            .nameHi("nameHi2")
            .nameKn("nameKn2")
            .nameTa("nameTa2")
            .hsnCode("hsnCode2")
            .imageKey("imageKey2")
            .keywords("keywords2");
    }

    public static Product getProductRandomSampleGenerator() {
        return new Product()
            .id(longCount.incrementAndGet())
            .name(UUID.randomUUID().toString())
            .nameTe(UUID.randomUUID().toString())
            .nameHi(UUID.randomUUID().toString())
            .nameKn(UUID.randomUUID().toString())
            .nameTa(UUID.randomUUID().toString())
            .hsnCode(UUID.randomUUID().toString())
            .imageKey(UUID.randomUUID().toString())
            .keywords(UUID.randomUUID().toString());
    }
}
