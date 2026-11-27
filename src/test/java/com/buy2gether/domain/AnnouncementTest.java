package com.buy2gether.domain;

import static com.buy2gether.domain.AnnouncementTestSamples.*;
import static com.buy2gether.domain.SocietyTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.buy2gether.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class AnnouncementTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Announcement.class);
        Announcement announcement1 = getAnnouncementSample1();
        Announcement announcement2 = new Announcement();
        assertThat(announcement1).isNotEqualTo(announcement2);

        announcement2.setId(announcement1.getId());
        assertThat(announcement1).isEqualTo(announcement2);

        announcement2 = getAnnouncementSample2();
        assertThat(announcement1).isNotEqualTo(announcement2);
    }

    @Test
    void societyTest() {
        Announcement announcement = getAnnouncementRandomSampleGenerator();
        Society societyBack = getSocietyRandomSampleGenerator();

        announcement.setSociety(societyBack);
        assertThat(announcement.getSociety()).isEqualTo(societyBack);

        announcement.society(null);
        assertThat(announcement.getSociety()).isNull();
    }
}
