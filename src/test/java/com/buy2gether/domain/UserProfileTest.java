package com.buy2gether.domain;

import static com.buy2gether.domain.SocietyTestSamples.*;
import static com.buy2gether.domain.UserProfileTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.buy2gether.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class UserProfileTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(UserProfile.class);
        UserProfile userProfile1 = getUserProfileSample1();
        UserProfile userProfile2 = new UserProfile();
        assertThat(userProfile1).isNotEqualTo(userProfile2);

        userProfile2.setId(userProfile1.getId());
        assertThat(userProfile1).isEqualTo(userProfile2);

        userProfile2 = getUserProfileSample2();
        assertThat(userProfile1).isNotEqualTo(userProfile2);
    }

    @Test
    void societyTest() {
        UserProfile userProfile = getUserProfileRandomSampleGenerator();
        Society societyBack = getSocietyRandomSampleGenerator();

        userProfile.setSociety(societyBack);
        assertThat(userProfile.getSociety()).isEqualTo(societyBack);

        userProfile.society(null);
        assertThat(userProfile.getSociety()).isNull();
    }
}
