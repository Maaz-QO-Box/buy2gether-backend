package com.buy2gether.domain;

import static com.buy2gether.domain.PriceTierTestSamples.*;
import static com.buy2gether.domain.ProductTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.buy2gether.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class PriceTierTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(PriceTier.class);
        PriceTier priceTier1 = getPriceTierSample1();
        PriceTier priceTier2 = new PriceTier();
        assertThat(priceTier1).isNotEqualTo(priceTier2);

        priceTier2.setId(priceTier1.getId());
        assertThat(priceTier1).isEqualTo(priceTier2);

        priceTier2 = getPriceTierSample2();
        assertThat(priceTier1).isNotEqualTo(priceTier2);
    }

    @Test
    void productTest() {
        PriceTier priceTier = getPriceTierRandomSampleGenerator();
        Product productBack = getProductRandomSampleGenerator();

        priceTier.setProduct(productBack);
        assertThat(priceTier.getProduct()).isEqualTo(productBack);

        priceTier.product(null);
        assertThat(priceTier.getProduct()).isNull();
    }
}
