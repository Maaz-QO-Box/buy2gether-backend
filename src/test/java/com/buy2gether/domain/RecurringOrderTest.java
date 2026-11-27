package com.buy2gether.domain;

import static com.buy2gether.domain.ProductTestSamples.*;
import static com.buy2gether.domain.RecurringOrderTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.buy2gether.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class RecurringOrderTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(RecurringOrder.class);
        RecurringOrder recurringOrder1 = getRecurringOrderSample1();
        RecurringOrder recurringOrder2 = new RecurringOrder();
        assertThat(recurringOrder1).isNotEqualTo(recurringOrder2);

        recurringOrder2.setId(recurringOrder1.getId());
        assertThat(recurringOrder1).isEqualTo(recurringOrder2);

        recurringOrder2 = getRecurringOrderSample2();
        assertThat(recurringOrder1).isNotEqualTo(recurringOrder2);
    }

    @Test
    void productTest() {
        RecurringOrder recurringOrder = getRecurringOrderRandomSampleGenerator();
        Product productBack = getProductRandomSampleGenerator();

        recurringOrder.setProduct(productBack);
        assertThat(recurringOrder.getProduct()).isEqualTo(productBack);

        recurringOrder.product(null);
        assertThat(recurringOrder.getProduct()).isNull();
    }
}
