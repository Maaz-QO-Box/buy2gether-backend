package com.buy2gether.domain;

import static com.buy2gether.domain.CampaignTestSamples.*;
import static com.buy2gether.domain.ProductTestSamples.*;
import static com.buy2gether.domain.SocietyTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.buy2gether.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class CampaignTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Campaign.class);
        Campaign campaign1 = getCampaignSample1();
        Campaign campaign2 = new Campaign();
        assertThat(campaign1).isNotEqualTo(campaign2);

        campaign2.setId(campaign1.getId());
        assertThat(campaign1).isEqualTo(campaign2);

        campaign2 = getCampaignSample2();
        assertThat(campaign1).isNotEqualTo(campaign2);
    }

    @Test
    void productTest() {
        Campaign campaign = getCampaignRandomSampleGenerator();
        Product productBack = getProductRandomSampleGenerator();

        campaign.setProduct(productBack);
        assertThat(campaign.getProduct()).isEqualTo(productBack);

        campaign.product(null);
        assertThat(campaign.getProduct()).isNull();
    }

    @Test
    void societyTest() {
        Campaign campaign = getCampaignRandomSampleGenerator();
        Society societyBack = getSocietyRandomSampleGenerator();

        campaign.setSociety(societyBack);
        assertThat(campaign.getSociety()).isEqualTo(societyBack);

        campaign.society(null);
        assertThat(campaign.getSociety()).isNull();
    }
}
