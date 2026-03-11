package ru.gorshkov.bank_rest.mapper;

import org.mapstruct.Mapper;
import ru.gorshkov.bank_rest.dto.CreateUserDto;
import ru.gorshkov.bank_rest.dto.ResponseUserDto;
import ru.gorshkov.bank_rest.dto.UserJwtDto;
import ru.gorshkov.bank_rest.entity.User;

@Mapper(componentModel = "spring")
public interface UserMapper {

    UserJwtDto toUserJwtDto(User user);

    User toUser(CreateUserDto createUserDto);

    ResponseUserDto toResponseUserDto(User user);
}
