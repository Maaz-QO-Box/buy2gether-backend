package com.buy2gether.service.mapper;

import static com.buy2gether.domain.OrderLineAsserts.*;
import static com.buy2gether.domain.OrderLineTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class OrderLineMapperTest {

    private OrderLineMapper orderLineMapper;

    @BeforeEach
    void setUp() {
        orderLineMapper = new OrderLineMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getOrderLineSample1();
        var actual = orderLineMapper.toEntity(orderLineMapper.toDto(expected));
        assertOrderLineAllPropertiesEquals(expected, actual);
    }
}
