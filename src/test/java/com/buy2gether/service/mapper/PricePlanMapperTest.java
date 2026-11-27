package com.buy2gether.service.mapper;

import static com.buy2gether.domain.PricePlanAsserts.*;
import static com.buy2gether.domain.PricePlanTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PricePlanMapperTest {

    private PricePlanMapper pricePlanMapper;

    @BeforeEach
    void setUp() {
        pricePlanMapper = new PricePlanMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getPricePlanSample1();
        var actual = pricePlanMapper.toEntity(pricePlanMapper.toDto(expected));
        assertPricePlanAllPropertiesEquals(expected, actual);
    }
}
