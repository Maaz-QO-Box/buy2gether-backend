package com.buy2gether.domain;

import static com.buy2gether.domain.PricePlanTestSamples.*;
import static com.buy2gether.domain.ProductTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.buy2gether.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class PricePlanTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(PricePlan.class);
        PricePlan pricePlan1 = getPricePlanSample1();
        PricePlan pricePlan2 = new PricePlan();
        assertThat(pricePlan1).isNotEqualTo(pricePlan2);

        pricePlan2.setId(pricePlan1.getId());
        assertThat(pricePlan1).isEqualTo(pricePlan2);

        pricePlan2 = getPricePlanSample2();
        assertThat(pricePlan1).isNotEqualTo(pricePlan2);
    }

    @Test
    void productTest() {
        PricePlan pricePlan = getPricePlanRandomSampleGenerator();
        Product productBack = getProductRandomSampleGenerator();

        pricePlan.setProduct(productBack);
        assertThat(pricePlan.getProduct()).isEqualTo(productBack);

        pricePlan.product(null);
        assertThat(pricePlan.getProduct()).isNull();
    }
}
