package com.buy2gether.service.mapper;

import com.buy2gether.domain.Announcement;
import com.buy2gether.domain.Society;
import com.buy2gether.domain.User;
import com.buy2gether.service.dto.AnnouncementDTO;
import com.buy2gether.service.dto.SocietyDTO;
import com.buy2gether.service.dto.UserDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Announcement} and its DTO {@link AnnouncementDTO}.
 */
@Mapper(componentModel = "spring")
public interface AnnouncementMapper extends EntityMapper<AnnouncementDTO, Announcement> {
    @Mapping(target = "society", source = "society", qualifiedByName = "societyName")
    @Mapping(target = "author", source = "author", qualifiedByName = "userLogin")
    AnnouncementDTO toDto(Announcement s);

    @Named("societyName")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    SocietyDTO toDtoSocietyName(Society society);

    @Named("userLogin")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "login", source = "login")
    UserDTO toDtoUserLogin(User user);
}
