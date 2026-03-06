package ru.gorshkov.bank_rest.service;

import ru.gorshkov.bank_rest.dto.CreateUserDto;
import ru.gorshkov.bank_rest.dto.DeleteUserDto;
import ru.gorshkov.bank_rest.dto.UpdateUserDto;

public interface UserService {
    void createUser(CreateUserDto createUserDto);

    void updateUserDto(UpdateUserDto updateUserDto);

    void delete(DeleteUserDto deleteUserDto);
}

