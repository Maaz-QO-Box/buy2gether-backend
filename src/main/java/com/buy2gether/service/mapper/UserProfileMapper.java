package com.buy2gether.service.mapper;

import com.buy2gether.domain.Society;
import com.buy2gether.domain.User;
import com.buy2gether.domain.UserProfile;
import com.buy2gether.service.dto.SocietyDTO;
import com.buy2gether.service.dto.UserDTO;
import com.buy2gether.service.dto.UserProfileDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link UserProfile} and its DTO {@link UserProfileDTO}.
 */
@Mapper(componentModel = "spring")
public interface UserProfileMapper extends EntityMapper<UserProfileDTO, UserProfile> {
    @Mapping(target = "user", source = "user", qualifiedByName = "userLogin")
    @Mapping(target = "society", source = "society", qualifiedByName = "societyName")
    UserProfileDTO toDto(UserProfile s);

    @Named("userLogin")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "login", source = "login")
    UserDTO toDtoUserLogin(User user);

    @Named("societyName")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    SocietyDTO toDtoSocietyName(Society society);
}
