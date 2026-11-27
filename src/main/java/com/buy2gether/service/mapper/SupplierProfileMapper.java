package com.buy2gether.service.mapper;

import com.buy2gether.domain.SupplierProfile;
import com.buy2gether.domain.User;
import com.buy2gether.service.dto.SupplierProfileDTO;
import com.buy2gether.service.dto.UserDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link SupplierProfile} and its DTO {@link SupplierProfileDTO}.
 */
@Mapper(componentModel = "spring")
public interface SupplierProfileMapper extends EntityMapper<SupplierProfileDTO, SupplierProfile> {
    @Mapping(target = "user", source = "user", qualifiedByName = "userLogin")
    SupplierProfileDTO toDto(SupplierProfile s);

    @Named("userLogin")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "login", source = "login")
    UserDTO toDtoUserLogin(User user);
}
