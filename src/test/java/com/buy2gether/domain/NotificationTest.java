package com.buy2gether.domain;

import static com.buy2gether.domain.NotificationTestSamples.*;
import static com.buy2gether.domain.SocietyTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.buy2gether.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class NotificationTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Notification.class);
        Notification notification1 = getNotificationSample1();
        Notification notification2 = new Notification();
        assertThat(notification1).isNotEqualTo(notification2);

        notification2.setId(notification1.getId());
        assertThat(notification1).isEqualTo(notification2);

        notification2 = getNotificationSample2();
        assertThat(notification1).isNotEqualTo(notification2);
    }

    @Test
    void societyTest() {
        Notification notification = getNotificationRandomSampleGenerator();
        Society societyBack = getSocietyRandomSampleGenerator();

        notification.setSociety(societyBack);
        assertThat(notification.getSociety()).isEqualTo(societyBack);

        notification.society(null);
        assertThat(notification.getSociety()).isNull();
    }
}
