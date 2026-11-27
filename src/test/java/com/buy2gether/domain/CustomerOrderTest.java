package com.buy2gether.domain;

import static com.buy2gether.domain.CustomerOrderTestSamples.*;
import static com.buy2gether.domain.OrderLineTestSamples.*;
import static com.buy2gether.domain.SocietyTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.buy2gether.web.rest.TestUtil;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class CustomerOrderTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(CustomerOrder.class);
        CustomerOrder customerOrder1 = getCustomerOrderSample1();
        CustomerOrder customerOrder2 = new CustomerOrder();
        assertThat(customerOrder1).isNotEqualTo(customerOrder2);

        customerOrder2.setId(customerOrder1.getId());
        assertThat(customerOrder1).isEqualTo(customerOrder2);

        customerOrder2 = getCustomerOrderSample2();
        assertThat(customerOrder1).isNotEqualTo(customerOrder2);
    }

    @Test
    void societyTest() {
        CustomerOrder customerOrder = getCustomerOrderRandomSampleGenerator();
        Society societyBack = getSocietyRandomSampleGenerator();

        customerOrder.setSociety(societyBack);
        assertThat(customerOrder.getSociety()).isEqualTo(societyBack);

        customerOrder.society(null);
        assertThat(customerOrder.getSociety()).isNull();
    }

    @Test
    void linesTest() {
        CustomerOrder customerOrder = getCustomerOrderRandomSampleGenerator();
        OrderLine orderLineBack = getOrderLineRandomSampleGenerator();

        customerOrder.addLines(orderLineBack);
        assertThat(customerOrder.getLines()).containsOnly(orderLineBack);
        assertThat(orderLineBack.getOrder()).isEqualTo(customerOrder);

        customerOrder.removeLines(orderLineBack);
        assertThat(customerOrder.getLines()).doesNotContain(orderLineBack);
        assertThat(orderLineBack.getOrder()).isNull();

        customerOrder.lines(new HashSet<>(Set.of(orderLineBack)));
        assertThat(customerOrder.getLines()).containsOnly(orderLineBack);
        assertThat(orderLineBack.getOrder()).isEqualTo(customerOrder);

        customerOrder.setLines(new HashSet<>());
        assertThat(customerOrder.getLines()).doesNotContain(orderLineBack);
        assertThat(orderLineBack.getOrder()).isNull();
    }
}
