package ru.gorshkov.bank_rest.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import ru.gorshkov.bank_rest.entity.enums.Roles;

import java.util.List;

public record UpdateUserDto(@NotNull(message = "ID пользователя обязателен")
                            Long Id,
                            @Size(max = 100, message = "Имя не может превышать 100 символов")
                            @Pattern(regexp = "^[а-яА-Яa-zA-Z\\s-]*$", message = "Имя может содержать только буквы, пробелы и дефис")
                            String firstName,
                            @Size(max = 100, message = "Фамилия не может превышать 100 символов")
                            @Pattern(regexp = "^[а-яА-Яa-zA-Z\\s-]*$", message = "Фамилия может содержать только буквы, пробелы и дефис")
                            String lastName,
                            @Pattern(regexp = "^[a-zA-Z0-9._-]+$",
                                    message = "Логин может содержать только латинские буквы, цифры и символы . _ -")
                            String login,
                            @Size(min = 6, message = "Пароль должен содержать минимум 6 символов")
                            String password,
                            @NotNull(message = "Роль не может быть null")
                            @Size(min = 1, message = "Должна быть хотя бы одна роль")
                            List<Roles> role) {
}
