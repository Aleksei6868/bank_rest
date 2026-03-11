package ru.gorshkov.bank_rest.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.gorshkov.bank_rest.dto.CreateUserDto;
import ru.gorshkov.bank_rest.dto.ResponseUserDto;
import ru.gorshkov.bank_rest.dto.UpdateUserDto;
import ru.gorshkov.bank_rest.entity.User;
import ru.gorshkov.bank_rest.entity.enums.Roles;
import ru.gorshkov.bank_rest.exception.customExceptions.DuplicateLoginException;
import ru.gorshkov.bank_rest.exception.customExceptions.UserNotFoundException;
import ru.gorshkov.bank_rest.mapper.UserMapper;
import ru.gorshkov.bank_rest.repository.UserRepository;
import ru.gorshkov.bank_rest.service.UserService;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void createUser(CreateUserDto createUserDto) {
        if (userRepository.existsByLogin(createUserDto.login())) {
            throw new DuplicateLoginException("Логин " + createUserDto.login() + " уже существует");
        }
        User user = userMapper.toUser(createUserDto);
        user.setPassword(passwordEncoder.encode(createUserDto.password()));
        user.setRoles(List.of(Roles.USER));
        userRepository.save(user);
    }

    @Override
    @Transactional
    public ResponseUserDto updateUser(Long id, UpdateUserDto updateUserDto) {
        User user = userRepository.findUserById(id)
                .orElseThrow(() -> new UserNotFoundException("Пользователь с " + id + " не найден"));

        Optional.ofNullable(updateUserDto.firstName()).ifPresent(user::setFirstName);
        Optional.ofNullable(updateUserDto.lastName()).ifPresent(user::setLastName);
        Optional.ofNullable(updateUserDto.login()).ifPresent(login -> {
            if (!login.equals(user.getLogin()) && userRepository.existsByLogin(login)) {
                throw new DuplicateLoginException("Логин " + login + " уже существует");
            }
        });
        Optional.ofNullable(updateUserDto.login()).ifPresent(user::setLogin);
        Optional.ofNullable(updateUserDto.password()).ifPresent(user::setPassword);
        Optional.ofNullable(updateUserDto.role()).ifPresent(user::setRoles);

        return userMapper.toResponseUserDto(user);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!userRepository.existsById(id)) {
            throw new UserNotFoundException("Пользователь с " + id + " не найден");
        }
        userRepository.deleteById(id);
    }

    @Override
    public User findUserById(Long userId) {
        return userRepository.findUserById(userId)
                .orElseThrow(() -> new UserNotFoundException("Пользователь с " + userId + " не найден"));
    }

    @Override
    public User findByLogin(String login) {
        return userRepository.findByLogin(login)
                .orElseThrow(() -> new UserNotFoundException("Пользователь с " + login + " не найден"));
    }
}
