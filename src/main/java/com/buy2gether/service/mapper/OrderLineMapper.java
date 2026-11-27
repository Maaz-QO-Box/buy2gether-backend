package com.buy2gether.service.mapper;

import com.buy2gether.domain.CustomerOrder;
import com.buy2gether.domain.OrderLine;
import com.buy2gether.domain.Product;
import com.buy2gether.service.dto.CustomerOrderDTO;
import com.buy2gether.service.dto.OrderLineDTO;
import com.buy2gether.service.dto.ProductDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link OrderLine} and its DTO {@link OrderLineDTO}.
 */
@Mapper(componentModel = "spring")
public interface OrderLineMapper extends EntityMapper<OrderLineDTO, OrderLine> {
    @Mapping(target = "order", source = "order", qualifiedByName = "customerOrderOrderCode")
    @Mapping(target = "product", source = "product", qualifiedByName = "productName")
    OrderLineDTO toDto(OrderLine s);

    @Named("customerOrderOrderCode")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "orderCode", source = "orderCode")
    CustomerOrderDTO toDtoCustomerOrderOrderCode(CustomerOrder customerOrder);

    @Named("productName")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    ProductDTO toDtoProductName(Product product);
}
