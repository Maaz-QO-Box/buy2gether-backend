package com.buy2gether.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.buy2gether.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class RecurringOrderDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(RecurringOrderDTO.class);
        RecurringOrderDTO recurringOrderDTO1 = new RecurringOrderDTO();
        recurringOrderDTO1.setId(1L);
        RecurringOrderDTO recurringOrderDTO2 = new RecurringOrderDTO();
        assertThat(recurringOrderDTO1).isNotEqualTo(recurringOrderDTO2);
        recurringOrderDTO2.setId(recurringOrderDTO1.getId());
        assertThat(recurringOrderDTO1).isEqualTo(recurringOrderDTO2);
        recurringOrderDTO2.setId(2L);
        assertThat(recurringOrderDTO1).isNotEqualTo(recurringOrderDTO2);
        recurringOrderDTO1.setId(null);
        assertThat(recurringOrderDTO1).isNotEqualTo(recurringOrderDTO2);
    }
}
