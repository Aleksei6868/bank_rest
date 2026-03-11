package ru.gorshkov.bank_rest.service;

import ru.gorshkov.bank_rest.dto.CreateUserDto;
import ru.gorshkov.bank_rest.dto.ResponseUserDto;
import ru.gorshkov.bank_rest.dto.UpdateUserDto;
import ru.gorshkov.bank_rest.entity.User;

import java.util.Optional;

public interface UserService {
    void createUser(CreateUserDto createUserDto);

    ResponseUserDto updateUser(Long id, UpdateUserDto updateUserDto);

    void delete(Long id);

    User findUserById(Long userId);

    User findByLogin(String login);
}

