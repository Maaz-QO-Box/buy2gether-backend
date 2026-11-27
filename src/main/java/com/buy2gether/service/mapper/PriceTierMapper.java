package com.buy2gether.service.mapper;

import com.buy2gether.domain.PriceTier;
import com.buy2gether.domain.Product;
import com.buy2gether.service.dto.PriceTierDTO;
import com.buy2gether.service.dto.ProductDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link PriceTier} and its DTO {@link PriceTierDTO}.
 */
@Mapper(componentModel = "spring")
public interface PriceTierMapper extends EntityMapper<PriceTierDTO, PriceTier> {
    @Mapping(target = "product", source = "product", qualifiedByName = "productName")
    PriceTierDTO toDto(PriceTier s);

    @Named("productName")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    ProductDTO toDtoProductName(Product product);
}
