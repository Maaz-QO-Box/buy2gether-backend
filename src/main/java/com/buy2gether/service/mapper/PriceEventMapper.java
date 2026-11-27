package com.buy2gether.service.mapper;

import com.buy2gether.domain.PriceEvent;
import com.buy2gether.domain.Product;
import com.buy2gether.service.dto.PriceEventDTO;
import com.buy2gether.service.dto.ProductDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link PriceEvent} and its DTO {@link PriceEventDTO}.
 */
@Mapper(componentModel = "spring")
public interface PriceEventMapper extends EntityMapper<PriceEventDTO, PriceEvent> {
    @Mapping(target = "product", source = "product", qualifiedByName = "productName")
    PriceEventDTO toDto(PriceEvent s);

    @Named("productName")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    ProductDTO toDtoProductName(Product product);
}
