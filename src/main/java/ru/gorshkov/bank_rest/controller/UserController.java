package ru.gorshkov.bank_rest.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.gorshkov.bank_rest.dto.CreateUserDto;
import ru.gorshkov.bank_rest.dto.DeleteUserDto;
import ru.gorshkov.bank_rest.dto.UpdateUserDto;
import ru.gorshkov.bank_rest.service.UserService;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping
    public void createUser(@Valid @RequestBody CreateUserDto createUserDto) {
        userService.createUser(createUserDto);
    }

    @PutMapping
    @PreAuthorize("hasRole('ADMIN')")
    public void updateUser(@Valid @RequestBody UpdateUserDto updateUserDto) {
        userService.updateUserDto(updateUserDto);
    }

    @DeleteMapping
    @PreAuthorize("hasRole('ADMIN')")
    public void deleteUser(@Valid @RequestBody DeleteUserDto deleteUserDto) {
        userService.delete(deleteUserDto);
    }
}
