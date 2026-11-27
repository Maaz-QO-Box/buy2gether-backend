package com.buy2gether.service.mapper;

import static com.buy2gether.domain.SupplierProfileAsserts.*;
import static com.buy2gether.domain.SupplierProfileTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SupplierProfileMapperTest {

    private SupplierProfileMapper supplierProfileMapper;

    @BeforeEach
    void setUp() {
        supplierProfileMapper = new SupplierProfileMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getSupplierProfileSample1();
        var actual = supplierProfileMapper.toEntity(supplierProfileMapper.toDto(expected));
        assertSupplierProfileAllPropertiesEquals(expected, actual);
    }
}
