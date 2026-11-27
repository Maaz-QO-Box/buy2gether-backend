package com.buy2gether.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.buy2gether.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class PriceEventDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(PriceEventDTO.class);
        PriceEventDTO priceEventDTO1 = new PriceEventDTO();
        priceEventDTO1.setId(1L);
        PriceEventDTO priceEventDTO2 = new PriceEventDTO();
        assertThat(priceEventDTO1).isNotEqualTo(priceEventDTO2);
        priceEventDTO2.setId(priceEventDTO1.getId());
        assertThat(priceEventDTO1).isEqualTo(priceEventDTO2);
        priceEventDTO2.setId(2L);
        assertThat(priceEventDTO1).isNotEqualTo(priceEventDTO2);
        priceEventDTO1.setId(null);
        assertThat(priceEventDTO1).isNotEqualTo(priceEventDTO2);
    }
}
