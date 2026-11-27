package com.buy2gether.service.mapper;

import static com.buy2gether.domain.PriceEventAsserts.*;
import static com.buy2gether.domain.PriceEventTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PriceEventMapperTest {

    private PriceEventMapper priceEventMapper;

    @BeforeEach
    void setUp() {
        priceEventMapper = new PriceEventMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getPriceEventSample1();
        var actual = priceEventMapper.toEntity(priceEventMapper.toDto(expected));
        assertPriceEventAllPropertiesEquals(expected, actual);
    }
}
