package com.buy2gether.service.mapper;

import com.buy2gether.domain.Invoice;
import com.buy2gether.domain.InvoiceLine;
import com.buy2gether.service.dto.InvoiceDTO;
import com.buy2gether.service.dto.InvoiceLineDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link InvoiceLine} and its DTO {@link InvoiceLineDTO}.
 */
@Mapper(componentModel = "spring")
public interface InvoiceLineMapper extends EntityMapper<InvoiceLineDTO, InvoiceLine> {
    @Mapping(target = "invoice", source = "invoice", qualifiedByName = "invoiceInvoiceNumber")
    InvoiceLineDTO toDto(InvoiceLine s);

    @Named("invoiceInvoiceNumber")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "invoiceNumber", source = "invoiceNumber")
    InvoiceDTO toDtoInvoiceInvoiceNumber(Invoice invoice);
}
