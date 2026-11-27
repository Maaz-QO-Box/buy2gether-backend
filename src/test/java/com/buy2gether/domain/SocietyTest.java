package com.buy2gether.domain;

import static com.buy2gether.domain.SocietyTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.buy2gether.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class SocietyTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Society.class);
        Society society1 = getSocietySample1();
        Society society2 = new Society();
        assertThat(society1).isNotEqualTo(society2);

        society2.setId(society1.getId());
        assertThat(society1).isEqualTo(society2);

        society2 = getSocietySample2();
        assertThat(society1).isNotEqualTo(society2);
    }
}
