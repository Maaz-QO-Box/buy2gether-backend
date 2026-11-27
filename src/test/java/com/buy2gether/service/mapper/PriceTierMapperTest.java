package com.buy2gether.service.mapper;

import static com.buy2gether.domain.PriceTierAsserts.*;
import static com.buy2gether.domain.PriceTierTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PriceTierMapperTest {

    private PriceTierMapper priceTierMapper;

    @BeforeEach
    void setUp() {
        priceTierMapper = new PriceTierMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getPriceTierSample1();
        var actual = priceTierMapper.toEntity(priceTierMapper.toDto(expected));
        assertPriceTierAllPropertiesEquals(expected, actual);
    }
}
