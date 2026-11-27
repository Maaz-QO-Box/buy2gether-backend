package com.buy2gether.service.mapper;

import static com.buy2gether.domain.SocietyAsserts.*;
import static com.buy2gether.domain.SocietyTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SocietyMapperTest {

    private SocietyMapper societyMapper;

    @BeforeEach
    void setUp() {
        societyMapper = new SocietyMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getSocietySample1();
        var actual = societyMapper.toEntity(societyMapper.toDto(expected));
        assertSocietyAllPropertiesEquals(expected, actual);
    }
}
