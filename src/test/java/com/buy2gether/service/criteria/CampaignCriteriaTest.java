package com.buy2gether.service.criteria;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import org.assertj.core.api.Condition;
import org.junit.jupiter.api.Test;

class CampaignCriteriaTest {

    @Test
    void newCampaignCriteriaHasAllFiltersNullTest() {
        var campaignCriteria = new CampaignCriteria();
        assertThat(campaignCriteria).is(criteriaFiltersAre(Objects::isNull));
    }

    @Test
    void campaignCriteriaFluentMethodsCreatesFiltersTest() {
        var campaignCriteria = new CampaignCriteria();

        setAllFilters(campaignCriteria);

        assertThat(campaignCriteria).is(criteriaFiltersAre(Objects::nonNull));
    }

    @Test
    void campaignCriteriaCopyCreatesNullFilterTest() {
        var campaignCriteria = new CampaignCriteria();
        var copy = campaignCriteria.copy();

        assertThat(campaignCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::isNull)),
            criteria -> assertThat(criteria).isEqualTo(campaignCriteria)
        );
    }

    @Test
    void campaignCriteriaCopyDuplicatesEveryExistingFilterTest() {
        var campaignCriteria = new CampaignCriteria();
        setAllFilters(campaignCriteria);

        var copy = campaignCriteria.copy();

        assertThat(campaignCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::nonNull)),
            criteria -> assertThat(criteria).isEqualTo(campaignCriteria)
        );
    }

    @Test
    void toStringVerifier() {
        var campaignCriteria = new CampaignCriteria();

        assertThat(campaignCriteria).hasToString("CampaignCriteria{}");
    }

    private static void setAllFilters(CampaignCriteria campaignCriteria) {
        campaignCriteria.id();
        campaignCriteria.confirmedQty();
        campaignCriteria.households();
        campaignCriteria.status();
        campaignCriteria.fulfilStatus();
        campaignCriteria.closesAt();
        campaignCriteria.productId();
        campaignCriteria.societyId();
        campaignCriteria.distinct();
    }

    private static Condition<CampaignCriteria> criteriaFiltersAre(Function<Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId()) &&
                condition.apply(criteria.getConfirmedQty()) &&
                condition.apply(criteria.getHouseholds()) &&
                condition.apply(criteria.getStatus()) &&
                condition.apply(criteria.getFulfilStatus()) &&
                condition.apply(criteria.getClosesAt()) &&
                condition.apply(criteria.getProductId()) &&
                condition.apply(criteria.getSocietyId()) &&
                condition.apply(criteria.getDistinct()),
            "every filter matches"
        );
    }

    private static Condition<CampaignCriteria> copyFiltersAre(CampaignCriteria copy, BiFunction<Object, Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId(), copy.getId()) &&
                condition.apply(criteria.getConfirmedQty(), copy.getConfirmedQty()) &&
                condition.apply(criteria.getHouseholds(), copy.getHouseholds()) &&
                condition.apply(criteria.getStatus(), copy.getStatus()) &&
                condition.apply(criteria.getFulfilStatus(), copy.getFulfilStatus()) &&
                condition.apply(criteria.getClosesAt(), copy.getClosesAt()) &&
                condition.apply(criteria.getProductId(), copy.getProductId()) &&
                condition.apply(criteria.getSocietyId(), copy.getSocietyId()) &&
                condition.apply(criteria.getDistinct(), copy.getDistinct()),
            "every filter matches"
        );
    }
}
