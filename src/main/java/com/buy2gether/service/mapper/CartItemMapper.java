package com.buy2gether.service.mapper;

import com.buy2gether.domain.CartItem;
import com.buy2gether.domain.Product;
import com.buy2gether.domain.User;
import com.buy2gether.service.dto.CartItemDTO;
import com.buy2gether.service.dto.ProductDTO;
import com.buy2gether.service.dto.UserDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link CartItem} and its DTO {@link CartItemDTO}.
 */
@Mapper(componentModel = "spring")
public interface CartItemMapper extends EntityMapper<CartItemDTO, CartItem> {
    @Mapping(target = "user", source = "user", qualifiedByName = "userLogin")
    @Mapping(target = "product", source = "product", qualifiedByName = "productName")
    CartItemDTO toDto(CartItem s);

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
