package com.buy2gether.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.buy2gether.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class PricePlanDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(PricePlanDTO.class);
        PricePlanDTO pricePlanDTO1 = new PricePlanDTO();
        pricePlanDTO1.setId(1L);
        PricePlanDTO pricePlanDTO2 = new PricePlanDTO();
        assertThat(pricePlanDTO1).isNotEqualTo(pricePlanDTO2);
        pricePlanDTO2.setId(pricePlanDTO1.getId());
        assertThat(pricePlanDTO1).isEqualTo(pricePlanDTO2);
        pricePlanDTO2.setId(2L);
        assertThat(pricePlanDTO1).isNotEqualTo(pricePlanDTO2);
        pricePlanDTO1.setId(null);
        assertThat(pricePlanDTO1).isNotEqualTo(pricePlanDTO2);
    }
}
