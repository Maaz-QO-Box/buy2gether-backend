package com.buy2gether.service.mapper;

import com.buy2gether.domain.Campaign;
import com.buy2gether.domain.Product;
import com.buy2gether.domain.Society;
import com.buy2gether.service.dto.CampaignDTO;
import com.buy2gether.service.dto.ProductDTO;
import com.buy2gether.service.dto.SocietyDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Campaign} and its DTO {@link CampaignDTO}.
 */
@Mapper(componentModel = "spring")
public interface CampaignMapper extends EntityMapper<CampaignDTO, Campaign> {
    @Mapping(target = "product", source = "product", qualifiedByName = "productName")
    @Mapping(target = "society", source = "society", qualifiedByName = "societyName")
    CampaignDTO toDto(Campaign s);

    @Named("productName")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    ProductDTO toDtoProductName(Product product);

    @Named("societyName")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    SocietyDTO toDtoSocietyName(Society society);
}
