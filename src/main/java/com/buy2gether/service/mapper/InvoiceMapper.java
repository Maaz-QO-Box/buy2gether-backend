package com.buy2gether.service.mapper;

import com.buy2gether.domain.CustomerOrder;
import com.buy2gether.domain.Invoice;
import com.buy2gether.domain.Society;
import com.buy2gether.domain.SupplierProfile;
import com.buy2gether.service.dto.CustomerOrderDTO;
import com.buy2gether.service.dto.InvoiceDTO;
import com.buy2gether.service.dto.SocietyDTO;
import com.buy2gether.service.dto.SupplierProfileDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Invoice} and its DTO {@link InvoiceDTO}.
 */
@Mapper(componentModel = "spring")
public interface InvoiceMapper extends EntityMapper<InvoiceDTO, Invoice> {
    @Mapping(target = "supplier", source = "supplier", qualifiedByName = "supplierProfileCompanyName")
    @Mapping(target = "order", source = "order", qualifiedByName = "customerOrderOrderCode")
    @Mapping(target = "society", source = "society", qualifiedByName = "societyName")
    InvoiceDTO toDto(Invoice s);

    @Named("supplierProfileCompanyName")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "companyName", source = "companyName")
    SupplierProfileDTO toDtoSupplierProfileCompanyName(SupplierProfile supplierProfile);

    @Named("customerOrderOrderCode")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "orderCode", source = "orderCode")
    CustomerOrderDTO toDtoCustomerOrderOrderCode(CustomerOrder customerOrder);

    @Named("societyName")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    SocietyDTO toDtoSocietyName(Society society);
}
