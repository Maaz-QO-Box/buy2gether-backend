package com.buy2gether.service.mapper;

import com.buy2gether.domain.Category;
import com.buy2gether.domain.Product;
import com.buy2gether.domain.SupplierProfile;
import com.buy2gether.service.dto.CategoryDTO;
import com.buy2gether.service.dto.ProductDTO;
import com.buy2gether.service.dto.SupplierProfileDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Product} and its DTO {@link ProductDTO}.
 */
@Mapper(componentModel = "spring")
public interface ProductMapper extends EntityMapper<ProductDTO, Product> {
    @Mapping(target = "category", source = "category", qualifiedByName = "categoryName")
    @Mapping(target = "supplier", source = "supplier", qualifiedByName = "supplierProfileCompanyName")
    ProductDTO toDto(Product s);

    @Named("categoryName")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    CategoryDTO toDtoCategoryName(Category category);

    @Named("supplierProfileCompanyName")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "companyName", source = "companyName")
    SupplierProfileDTO toDtoSupplierProfileCompanyName(SupplierProfile supplierProfile);
}
