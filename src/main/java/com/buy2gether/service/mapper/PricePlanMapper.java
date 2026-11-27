package com.buy2gether.service.mapper;

import com.buy2gether.domain.PricePlan;
import com.buy2gether.domain.Product;
import com.buy2gether.domain.User;
import com.buy2gether.service.dto.PricePlanDTO;
import com.buy2gether.service.dto.ProductDTO;
import com.buy2gether.service.dto.UserDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link PricePlan} and its DTO {@link PricePlanDTO}.
 */
@Mapper(componentModel = "spring")
public interface PricePlanMapper extends EntityMapper<PricePlanDTO, PricePlan> {
    @Mapping(target = "user", source = "user", qualifiedByName = "userLogin")
    @Mapping(target = "product", source = "product", qualifiedByName = "productName")
    PricePlanDTO toDto(PricePlan s);

    @Named("userLogin")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "login", source = "login")
    UserDTO toDtoUserLogin(User user);

    @Named("productName")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    ProductDTO toDtoProductName(Product product);
}
