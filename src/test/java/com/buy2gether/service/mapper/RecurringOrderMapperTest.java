package com.buy2gether.service.mapper;

import static com.buy2gether.domain.RecurringOrderAsserts.*;
import static com.buy2gether.domain.RecurringOrderTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class RecurringOrderMapperTest {

    private RecurringOrderMapper recurringOrderMapper;

    @BeforeEach
    void setUp() {
        recurringOrderMapper = new RecurringOrderMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getRecurringOrderSample1();
        var actual = recurringOrderMapper.toEntity(recurringOrderMapper.toDto(expected));
        assertRecurringOrderAllPropertiesEquals(expected, actual);
    }
}
