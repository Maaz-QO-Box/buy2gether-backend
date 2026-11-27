package com.buy2gether.service.mapper;

import com.buy2gether.domain.Notification;
import com.buy2gether.domain.Society;
import com.buy2gether.domain.User;
import com.buy2gether.service.dto.NotificationDTO;
import com.buy2gether.service.dto.SocietyDTO;
import com.buy2gether.service.dto.UserDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Notification} and its DTO {@link NotificationDTO}.
 */
@Mapper(componentModel = "spring")
public interface NotificationMapper extends EntityMapper<NotificationDTO, Notification> {
    @Mapping(target = "user", source = "user", qualifiedByName = "userLogin")
    @Mapping(target = "society", source = "society", qualifiedByName = "societyName")
    NotificationDTO toDto(Notification s);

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
