package com.buy2gether.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class InvoiceLineTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    public static InvoiceLine getInvoiceLineSample1() {
        return new InvoiceLine().id(1L).description("description1").hsnCode("hsnCode1").unit("unit1");
    }

    public static InvoiceLine getInvoiceLineSample2() {
        return new InvoiceLine().id(2L).description("description2").hsnCode("hsnCode2").unit("unit2");
    }

    public static InvoiceLine getInvoiceLineRandomSampleGenerator() {
        return new InvoiceLine()
            .id(longCount.incrementAndGet())
            .description(UUID.randomUUID().toString())
            .hsnCode(UUID.randomUUID().toString())
            .unit(UUID.randomUUID().toString());
    }
}
