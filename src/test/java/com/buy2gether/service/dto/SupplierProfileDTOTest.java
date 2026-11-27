package com.buy2gether.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.buy2gether.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class SupplierProfileDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(SupplierProfileDTO.class);
        SupplierProfileDTO supplierProfileDTO1 = new SupplierProfileDTO();
        supplierProfileDTO1.setId(1L);
        SupplierProfileDTO supplierProfileDTO2 = new SupplierProfileDTO();
        assertThat(supplierProfileDTO1).isNotEqualTo(supplierProfileDTO2);
        supplierProfileDTO2.setId(supplierProfileDTO1.getId());
        assertThat(supplierProfileDTO1).isEqualTo(supplierProfileDTO2);
        supplierProfileDTO2.setId(2L);
        assertThat(supplierProfileDTO1).isNotEqualTo(supplierProfileDTO2);
        supplierProfileDTO1.setId(null);
        assertThat(supplierProfileDTO1).isNotEqualTo(supplierProfileDTO2);
    }
}
