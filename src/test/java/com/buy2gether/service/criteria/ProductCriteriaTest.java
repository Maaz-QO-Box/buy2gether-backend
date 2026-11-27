package com.buy2gether.service.criteria;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import org.assertj.core.api.Condition;
import org.junit.jupiter.api.Test;

class ProductCriteriaTest {

    @Test
    void newProductCriteriaHasAllFiltersNullTest() {
        var productCriteria = new ProductCriteria();
        assertThat(productCriteria).is(criteriaFiltersAre(Objects::isNull));
    }

    @Test
    void productCriteriaFluentMethodsCreatesFiltersTest() {
        var productCriteria = new ProductCriteria();

        setAllFilters(productCriteria);

        assertThat(productCriteria).is(criteriaFiltersAre(Objects::nonNull));
    }

    @Test
    void productCriteriaCopyCreatesNullFilterTest() {
        var productCriteria = new ProductCriteria();
        var copy = productCriteria.copy();

        assertThat(productCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::isNull)),
            criteria -> assertThat(criteria).isEqualTo(productCriteria)
        );
    }

    @Test
    void productCriteriaCopyDuplicatesEveryExistingFilterTest() {
        var productCriteria = new ProductCriteria();
        setAllFilters(productCriteria);

        var copy = productCriteria.copy();

        assertThat(productCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::nonNull)),
            criteria -> assertThat(criteria).isEqualTo(productCriteria)
        );
    }

    @Test
    void toStringVerifier() {
        var productCriteria = new ProductCriteria();

        assertThat(productCriteria).hasToString("ProductCriteria{}");
    }

    private static void setAllFilters(ProductCriteria productCriteria) {
        productCriteria.id();
        productCriteria.name();
        productCriteria.nameTe();
        productCriteria.nameHi();
        productCriteria.nameKn();
        productCriteria.nameTa();
        productCriteria.unit();
        productCriteria.regularPrice();
        productCriteria.floorPrice();
        productCriteria.gstRate();
        productCriteria.hsnCode();
        productCriteria.imageKey();
        productCriteria.keywords();
        productCriteria.fresh();
        productCriteria.active();
        productCriteria.stock();
        productCriteria.closesAt();
        productCriteria.categoryId();
        productCriteria.supplierId();
        productCriteria.tiersId();
        productCriteria.distinct();
    }

    private static Condition<ProductCriteria> criteriaFiltersAre(Function<Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId()) &&
                condition.apply(criteria.getName()) &&
                condition.apply(criteria.getNameTe()) &&
                condition.apply(criteria.getNameHi()) &&
                condition.apply(criteria.getNameKn()) &&
                condition.apply(criteria.getNameTa()) &&
                condition.apply(criteria.getUnit()) &&
                condition.apply(criteria.getRegularPrice()) &&
                condition.apply(criteria.getFloorPrice()) &&
                condition.apply(criteria.getGstRate()) &&
                condition.apply(criteria.getHsnCode()) &&
                condition.apply(criteria.getImageKey()) &&
                condition.apply(criteria.getKeywords()) &&
                condition.apply(criteria.getFresh()) &&
                condition.apply(criteria.getActive()) &&
                condition.apply(criteria.getStock()) &&
                condition.apply(criteria.getClosesAt()) &&
                condition.apply(criteria.getCategoryId()) &&
                condition.apply(criteria.getSupplierId()) &&
                condition.apply(criteria.getTiersId()) &&
                condition.apply(criteria.getDistinct()),
            "every filter matches"
        );
    }

    private static Condition<ProductCriteria> copyFiltersAre(ProductCriteria copy, BiFunction<Object, Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId(), copy.getId()) &&
                condition.apply(criteria.getName(), copy.getName()) &&
                condition.apply(criteria.getNameTe(), copy.getNameTe()) &&
                condition.apply(criteria.getNameHi(), copy.getNameHi()) &&
                condition.apply(criteria.getNameKn(), copy.getNameKn()) &&
                condition.apply(criteria.getNameTa(), copy.getNameTa()) &&
                condition.apply(criteria.getUnit(), copy.getUnit()) &&
                condition.apply(criteria.getRegularPrice(), copy.getRegularPrice()) &&
                condition.apply(criteria.getFloorPrice(), copy.getFloorPrice()) &&
                condition.apply(criteria.getGstRate(), copy.getGstRate()) &&
                condition.apply(criteria.getHsnCode(), copy.getHsnCode()) &&
                condition.apply(criteria.getImageKey(), copy.getImageKey()) &&
                condition.apply(criteria.getKeywords(), copy.getKeywords()) &&
                condition.apply(criteria.getFresh(), copy.getFresh()) &&
                condition.apply(criteria.getActive(), copy.getActive()) &&
                condition.apply(criteria.getStock(), copy.getStock()) &&
                condition.apply(criteria.getClosesAt(), copy.getClosesAt()) &&
                condition.apply(criteria.getCategoryId(), copy.getCategoryId()) &&
                condition.apply(criteria.getSupplierId(), copy.getSupplierId()) &&
                condition.apply(criteria.getTiersId(), copy.getTiersId()) &&
                condition.apply(criteria.getDistinct(), copy.getDistinct()),
            "every filter matches"
        );
    }
}
