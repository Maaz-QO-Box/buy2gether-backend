package com.buy2gether.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class SupplierProfileTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    public static SupplierProfile getSupplierProfileSample1() {
        return new SupplierProfile()
            .id(1L)
            .companyName("companyName1")
            .gstin("gstin1")
            .pan("pan1")
            .address("address1")
            .city("city1")
            .state("state1")
            .pincode("pincode1")
            .invoicePrefix("invoicePrefix1")
            .nextInvoiceNo(1L);
    }

    public static SupplierProfile getSupplierProfileSample2() {
        return new SupplierProfile()
            .id(2L)
            .companyName("companyName2")
            .gstin("gstin2")
            .pan("pan2")
            .address("address2")
            .city("city2")
            .state("state2")
            .pincode("pincode2")
            .invoicePrefix("invoicePrefix2")
            .nextInvoiceNo(2L);
    }

    public static SupplierProfile getSupplierProfileRandomSampleGenerator() {
        return new SupplierProfile()
            .id(longCount.incrementAndGet())
            .companyName(UUID.randomUUID().toString())
            .gstin(UUID.randomUUID().toString())
            .pan(UUID.randomUUID().toString())
            .address(UUID.randomUUID().toString())
            .city(UUID.randomUUID().toString())
            .state(UUID.randomUUID().toString())
            .pincode(UUID.randomUUID().toString())
            .invoicePrefix(UUID.randomUUID().toString())
            .nextInvoiceNo(longCount.incrementAndGet());
    }
}
