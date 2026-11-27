package com.buy2gether.domain;

import static com.buy2gether.domain.CategoryTestSamples.*;
import static com.buy2gether.domain.PriceTierTestSamples.*;
import static com.buy2gether.domain.ProductTestSamples.*;
import static com.buy2gether.domain.SupplierProfileTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.buy2gether.web.rest.TestUtil;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class ProductTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Product.class);
        Product product1 = getProductSample1();
        Product product2 = new Product();
        assertThat(product1).isNotEqualTo(product2);

        product2.setId(product1.getId());
        assertThat(product1).isEqualTo(product2);

        product2 = getProductSample2();
        assertThat(product1).isNotEqualTo(product2);
    }

    @Test
    void categoryTest() {
        Product product = getProductRandomSampleGenerator();
        Category categoryBack = getCategoryRandomSampleGenerator();

        product.setCategory(categoryBack);
        assertThat(product.getCategory()).isEqualTo(categoryBack);

        product.category(null);
        assertThat(product.getCategory()).isNull();
    }

    @Test
    void supplierTest() {
        Product product = getProductRandomSampleGenerator();
        SupplierProfile supplierProfileBack = getSupplierProfileRandomSampleGenerator();

        product.setSupplier(supplierProfileBack);
        assertThat(product.getSupplier()).isEqualTo(supplierProfileBack);

        product.supplier(null);
        assertThat(product.getSupplier()).isNull();
    }

    @Test
    void tiersTest() {
        Product product = getProductRandomSampleGenerator();
        PriceTier priceTierBack = getPriceTierRandomSampleGenerator();

        product.addTiers(priceTierBack);
        assertThat(product.getTiers()).containsOnly(priceTierBack);
        assertThat(priceTierBack.getProduct()).isEqualTo(product);

        product.removeTiers(priceTierBack);
        assertThat(product.getTiers()).doesNotContain(priceTierBack);
        assertThat(priceTierBack.getProduct()).isNull();

        product.tiers(new HashSet<>(Set.of(priceTierBack)));
        assertThat(product.getTiers()).containsOnly(priceTierBack);
        assertThat(priceTierBack.getProduct()).isEqualTo(product);

        product.setTiers(new HashSet<>());
        assertThat(product.getTiers()).doesNotContain(priceTierBack);
        assertThat(priceTierBack.getProduct()).isNull();
    }
}
