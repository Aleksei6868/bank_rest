package ru.gorshkov.bank_rest.service.impl;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.gorshkov.bank_rest.dto.CreateUserDto;
import ru.gorshkov.bank_rest.dto.DeleteUserDto;
import ru.gorshkov.bank_rest.dto.UpdateUserDto;
import ru.gorshkov.bank_rest.entity.User;
import ru.gorshkov.bank_rest.mapper.UserMapper;
import ru.gorshkov.bank_rest.repository.UserRepository;
import ru.gorshkov.bank_rest.service.UserService;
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
        User user = userMapper.toUser(createUserDto);
        user.setPassword(passwordEncoder.encode(createUserDto.password()));
        userRepository.save(user);
    }

    @Override
    @Transactional
    public void updateUserDto(UpdateUserDto updateUserDto) {
        User user = userRepository.findUserById(updateUserDto.Id())
                .orElseThrow(() -> new EntityNotFoundException("User is not found"));

        Optional.ofNullable(updateUserDto.firstName()).ifPresent(user::setFirstName);
        Optional.ofNullable(updateUserDto.lastName()).ifPresent(user::setLastName);
        Optional.ofNullable(updateUserDto.login()).ifPresent(user::setLogin);
        Optional.ofNullable(updateUserDto.password()).ifPresent(user::setPassword);
        Optional.ofNullable(updateUserDto.role()).ifPresent(user::setRoles);
    }

    @Override
    @Transactional
    public void delete(DeleteUserDto deleteUserDto) {
        userRepository.deleteByLogin(deleteUserDto.login());
    }
}
