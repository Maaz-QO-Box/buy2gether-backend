package com.buy2gether.domain;

import static com.buy2gether.domain.PriceEventTestSamples.*;
import static com.buy2gether.domain.ProductTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.buy2gether.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class PriceEventTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(PriceEvent.class);
        PriceEvent priceEvent1 = getPriceEventSample1();
        PriceEvent priceEvent2 = new PriceEvent();
        assertThat(priceEvent1).isNotEqualTo(priceEvent2);

        priceEvent2.setId(priceEvent1.getId());
        assertThat(priceEvent1).isEqualTo(priceEvent2);

        priceEvent2 = getPriceEventSample2();
        assertThat(priceEvent1).isNotEqualTo(priceEvent2);
    }

    @Test
    void productTest() {
        PriceEvent priceEvent = getPriceEventRandomSampleGenerator();
        Product productBack = getProductRandomSampleGenerator();

        priceEvent.setProduct(productBack);
        assertThat(priceEvent.getProduct()).isEqualTo(productBack);

        priceEvent.product(null);
        assertThat(priceEvent.getProduct()).isNull();
    }
}
