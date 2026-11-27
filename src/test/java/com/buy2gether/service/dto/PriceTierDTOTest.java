package com.buy2gether.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.buy2gether.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class PriceTierDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(PriceTierDTO.class);
        PriceTierDTO priceTierDTO1 = new PriceTierDTO();
        priceTierDTO1.setId(1L);
        PriceTierDTO priceTierDTO2 = new PriceTierDTO();
        assertThat(priceTierDTO1).isNotEqualTo(priceTierDTO2);
        priceTierDTO2.setId(priceTierDTO1.getId());
        assertThat(priceTierDTO1).isEqualTo(priceTierDTO2);
        priceTierDTO2.setId(2L);
        assertThat(priceTierDTO1).isNotEqualTo(priceTierDTO2);
        priceTierDTO1.setId(null);
        assertThat(priceTierDTO1).isNotEqualTo(priceTierDTO2);
    }
}
