package com.buy2gether.domain;

import static com.buy2gether.domain.SupplierProfileTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.buy2gether.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class SupplierProfileTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(SupplierProfile.class);
        SupplierProfile supplierProfile1 = getSupplierProfileSample1();
        SupplierProfile supplierProfile2 = new SupplierProfile();
        assertThat(supplierProfile1).isNotEqualTo(supplierProfile2);

        supplierProfile2.setId(supplierProfile1.getId());
        assertThat(supplierProfile1).isEqualTo(supplierProfile2);

        supplierProfile2 = getSupplierProfileSample2();
        assertThat(supplierProfile1).isNotEqualTo(supplierProfile2);
    }
}
